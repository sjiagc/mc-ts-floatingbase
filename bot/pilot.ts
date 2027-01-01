// Drives a floating base. Its driver's client moves it and tells the server where it is, so a bot that drives has to do what
// FbEntity does on the client: updateMotion, drive and move, once a tick. Angles are Minecraft's, in degrees.

import type { Block } from 'mc-ts-bot'

export interface Position { x: number, y: number, z: number }
/** How far to turn (degrees) and rise (blocks) in a tick, and how much to drive forward (-1 to 1). */
export interface Input { forward?: number, turn?: number, rise?: number }
type Axis = keyof Position
/** minX, minY, minZ, maxX, maxY, maxZ */
type Box = number[]

const AXES = ['x', 'y', 'z'] as const
const MOMENTUM = 0.05
// A player's forward input. Less than a full step is allowed: it's what the client sends the server that counts.
const MAX_INPUT = 0.98
const WATER_SPEED = 1 / 1.5
const LAVA_SPEED = 1 / 2
const LANDING_SPEED = 0.15
const LANDING_SLOWDOWN_DISTANCE = 1.5
const EPSILON = 1e-7

export class Pilot {
  /** A block, or null where the world isn't loaded. */
  blockAt: (x: number, y: number, z: number) => Block | null
  /** The base's. */
  size: { width: number, height: number }
  turnSpeed = 3 // degrees in a tick: the default of FbConfig.TURN_SPEED
  position: Position = { x: 0, y: 0, z: 0 }
  yaw = 0
  motion: Position = { x: 0, y: 0, z: 0 }
  turning = 0
  onGround = false
  blocked = false

  constructor ({ blockAt, size }: Pick<Pilot, 'blockAt' | 'size'>) {
    this.blockAt = blockAt
    this.size = size
  }

  /** Puts the base where the server says it is. */
  reset ({ x, y, z }: Position, yaw: number): void {
    this.position = { x, y, z }
    this.yaw = yaw
    this.motion = { x: 0, y: 0, z: 0 }
    this.turning = 0
    this.onGround = false
    this.blocked = false
  }

  /**
   * Moves the base one tick, as far as its speed allows.
   */
  tick ({ forward = 0, turn = 0, rise = 0 }: Input, hasPower: boolean): void {
    const { motion, position } = this
    if (!hasPower) {
      forward = turn = 0
      rise = this.inWater() ? Math.max(rise, 0) : Math.min(rise, 0)
    }
    const speed = this.inFluid('lava') ? LAVA_SPEED : this.inWater() ? WATER_SPEED : 1

    motion.x *= MOMENTUM
    motion.y = motion.y * MOMENTUM - (this.onGround ? 0.2 : 0)
    motion.z *= MOMENTUM
    this.turning *= MOMENTUM

    this.turning += clamp(turn - this.turning, this.turnSpeed * speed)
    this.yaw = wrapDegrees(this.yaw + this.turning)
    const radians = this.yaw * Math.PI / 180
    const push = clamp(forward, 1) * MAX_INPUT * speed
    motion.x -= Math.sin(radians) * push
    motion.z += Math.cos(radians) * push
    motion.y += clamp(rise - motion.y, 1) * speed / (this.afloat() ? 25 : 1)

    const moved = this.#collide(motion)
    position.x += moved.x
    position.y += moved.y
    position.z += moved.z
    this.onGround = motion.y < 0 && moved.y > motion.y + EPSILON
    this.blocked = Math.abs(moved.x - motion.x) > EPSILON || Math.abs(moved.z - motion.z) > EPSILON
    for (const axis of AXES) {
      if (Math.abs(moved[axis] - motion[axis]) > EPSILON) motion[axis] = 0
    }
  }

  // ---- Surroundings ----

  box ({ x, y, z } = this.position): Box {
    const half = this.size.width / 2
    return [x - half, y, z - half, x + half, y + this.size.height, z + half]
  }

  inWater (): boolean { return this.inFluid('water') }

  inFluid (fluid: 'water' | 'lava'): boolean {
    const [minX, minY, minZ, maxX, maxY, maxZ] = this.box().map((value, index) => value + (index < 3 ? 0.001 : -0.001))
    for (let y = Math.floor(minY); y <= Math.floor(maxY); ++y) {
      for (let x = Math.floor(minX); x <= Math.floor(maxX); ++x) {
        for (let z = Math.floor(minZ); z <= Math.floor(maxZ); ++z) {
          if (this.#hasFluid(x, y, z, fluid)) return true
        }
      }
    }
    return false
  }

  /** Floating at the water's surface (FbEntity.isAboveWater). */
  afloat (): boolean {
    const { x, y, z } = this.position
    return this.#hasFluid(x, y, z, 'water') && !this.#hasFluid(x, y + 1.5, z, 'water') && !this.blockAt(x, y + 1.5, z)?.shapes.length
  }

  landed (): boolean { return this.onGround || this.inWater() || this.inFluid('lava') }

  /** How fast to come down here: slowly for the last stretch, as auto-landing does. */
  landingSpeed (): number {
    const { x, y, z } = this.position
    const below = this.#collide({ x: 0, y: -LANDING_SLOWDOWN_DISTANCE, z: 0 }).y
    if (below > -LANDING_SLOWDOWN_DISTANCE + EPSILON) return LANDING_SPEED
    for (let depth = 0.25; depth <= LANDING_SLOWDOWN_DISTANCE; depth += 0.25) {
      if (this.#hasFluid(x, y - depth, z, 'water') || this.#hasFluid(x, y - depth, z, 'lava')) return LANDING_SPEED
    }
    return 1
  }

  #hasFluid (x: number, y: number, z: number, fluid: 'water' | 'lava'): boolean {
    const block = this.blockAt(x, y, z)
    return block != null && (block.name === fluid || (fluid === 'water' && block.getProperties().waterlogged === true))
  }

  /** How much of a movement blocks allow: up and down first, then the longer of the other two. */
  #collide (motion: Position): Position {
    const box = this.box()
    const obstacles = this.#obstacles(box, motion)
    const moved = { x: 0, y: 0, z: 0 }
    const axes: Axis[] = Math.abs(motion.x) >= Math.abs(motion.z) ? ['y', 'x', 'z'] : ['y', 'z', 'x']
    for (const axis of axes) {
      const a = 'xyz'.indexOf(axis)
      const others = [0, 1, 2].filter(other => other !== a)
      let distance = motion[axis]
      for (const obstacle of obstacles) {
        if (!others.every(o => box[o] < obstacle[o + 3] - EPSILON && box[o + 3] > obstacle[o] + EPSILON)) continue
        if (distance > 0 && obstacle[a] >= box[a + 3] - EPSILON) distance = Math.min(distance, Math.max(0, obstacle[a] - box[a + 3]))
        if (distance < 0 && obstacle[a + 3] <= box[a] + EPSILON) distance = Math.max(distance, Math.min(0, obstacle[a + 3] - box[a]))
      }
      box[a] += distance
      box[a + 3] += distance
      moved[axis] = distance
    }
    return moved
  }

  /** The collision boxes of blocks in a box's way. Where the world isn't loaded, it's solid: nothing is known to be free. */
  #obstacles (box: Box, motion: Position): Box[] {
    const reach = AXES.map((axis, a) => [
      Math.floor(box[a] + Math.min(0, motion[axis]) - EPSILON),
      Math.floor(box[a + 3] + Math.max(0, motion[axis]) + EPSILON)
    ])
    const obstacles: Box[] = []
    // A block below can reach up into the space above it, like a fence.
    for (let y = reach[1][0] - 1; y <= reach[1][1]; ++y) {
      for (let x = reach[0][0]; x <= reach[0][1]; ++x) {
        for (let z = reach[2][0]; z <= reach[2][1]; ++z) {
          const shapes = this.blockAt(x, y, z)?.shapes ?? [[0, 0, 0, 1, 1, 1]]
          for (const shape of shapes as Box[]) obstacles.push(shape.map((value, index) => value + [x, y, z][index % 3]))
        }
      }
    }
    return obstacles
  }
}

function clamp (value: number, limit: number): number { return Math.max(-limit, Math.min(limit, value)) }

export function wrapDegrees (degrees: number): number { return ((degrees + 180) % 360 + 360) % 360 - 180 }

/** The yaw of the direction from one point to another. */
export function yawTo (from: Omit<Position, 'y'>, to: Omit<Position, 'y'>): number { return Math.atan2(from.x - to.x, to.z - from.z) * 180 / Math.PI }
