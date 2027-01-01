'use strict'

// What bots of mc-ts-bot can do with floating bases: bot.floatingBase. See doc/spec/bot.md.

const { entities } = require('./plugin.json')
const { Panel } = require('./panel')
const { Pilot, wrapDegrees, yawTo } = require('./pilot')

const BASE = 'ts:fb'
const ROCKET = 'ts:fb_rocket'

// FbEntity: where players' feet go (x is towards the front, z to the side), and how far they can look away from the way
// their seat faces.
const SEATS = [[1.25, 2.2, 0], [0, 2.2, -1], [0, 2.2, 1], [-1.5, 2.2, -1], [-1.5, 2.2, 1]]
const MAX_VIEW_ANGLE = 105

// Progress a flight has to make in this many ticks, or it's stuck.
const STUCK_TICKS = 100

class FloatingBase {
  #bot
  #context
  #pilot
  #steer = null // what flying does each tick: returns the pilot's input

  constructor (bot, context) {
    this.#bot = bot
    this.#context = context
    this.#pilot = new Pilot({
      blockAt: (x, y, z) => bot.blockAt(new context.Vec3(Math.floor(x), Math.floor(y), Math.floor(z)), false),
      size: entities[BASE]
    })
    bot.on('mount', () => this.#takeOver())
    context.onVehicleTick(BASE, () => this.#tick())
    // The server didn't accept a movement and says where the base is.
    bot._client.on('vehicle_move', packet => {
      if (this.ridden) this.#pilot.reset(packet, packet.yaw)
    })
  }

  // ---- Bases ----

  /** The base the bot is on, or null. */
  get ridden () { return this.#bot.vehicle?.name === BASE ? this.#bot.vehicle : null }

  /** Whether the bot drives the base it's on: the first player aboard does. */
  get driving () { return this.ridden !== null && this.ridden.passengers[0] === this.#bot.entity }

  nearest () { return this.#bot.nearestEntity(entity => entity.name === BASE) }

  electricity (base = this.#onBase()) { return this.#context.entityData(base).electricity ?? 0 }

  /** Places a base from the bot's inventory on a block. */
  async place (block) {
    await this.#hold(BASE)
    await this.#bot.lookAt(block.position.offset(0.5, 1, 0.5), true)
    return this.#spawned(BASE, () => this.#bot.activateItem(), 'place the base')
  }

  /** Turns an empty base back into an item, which drops where the base was. */
  async shrink (base) {
    await this.#hold('ts:fb_shrink_ray')
    await this.#bot.lookAt(base.position.offset(0, base.height / 2, 0), true)
    await this.#context.expect({
      what: 'shrink the base', act: () => this.#bot.attack(base), event: 'entityGone', matches: entity => entity === base
    })
  }

  /** Gets on a base. */
  async board (base = this.nearest()) {
    if (!base) throw new Error('There is no floating base near')
    if (this.ridden === base) return base
    // A ticket in hand is for mobs, and sneaking opens the panel.
    if (this.#bot.heldItem?.name === 'ts:fb_ticket') await this.#bot.unequip('hand')
    this.#bot.setControlState('sneak', false)
    await this.#context.expect({
      what: 'board the base', act: () => this.#bot.activateEntity(base), event: 'mount', matches: () => this.ridden === base
    })
    return base
  }

  /** Gets off. Only possible on the ground or at the water's surface. */
  async getOff () {
    this.#onBase()
    await this.#context.expect({ what: 'get off the base', act: () => this.#context.send('ts_floatingbase:get_off'), event: 'dismount' })
  }

  /** Puts a mob on the nearest base with a free place, or lets it off if it's on one. Uses up an FB Ticket. */
  async useTicket (mob) {
    await this.#hold('ts:fb_ticket')
    const { vehicle = null } = mob
    await this.#context.expect({
      what: 'use the ticket',
      act: () => this.#bot.activateEntity(mob),
      emitter: this.#bot._client,
      event: 'set_passengers',
      matches: () => (mob.vehicle ?? null) !== vehicle
    })
  }

  // ---- Flying ----

  /**
   * Flies to a position: climbs, turns, flies there at cruising height and goes to the position's height. It climbs over what's
   * in the way.
   *
   * @param options cruise: the height to fly at; reach: how close is close enough, in blocks
   */
  async flyTo ({ x, y, z }, { cruise = Math.max(this.#onBase().position.y, y) + 4, reach = 0.5 } = {}) {
    const pilot = this.#pilot
    const target = { x, y, z }
    await this.#fly(() => {
      const distance = Math.hypot(x - pilot.position.x, z - pilot.position.z)
      if (distance <= reach) {
        const rise = y - pilot.position.y
        return Math.abs(rise) < 0.1 || (rise < 0 && pilot.onGround) ? null : { rise }
      }
      if (pilot.blocked) cruise = pilot.position.y + 2
      const turn = wrapDegrees(yawTo(pilot.position, target) - pilot.yaw)
      const rise = Math.max(0, cruise - pilot.position.y)
      const ready = rise < 0.5 && Math.abs(turn) < 2
      return { rise, turn, forward: ready ? Math.min(1, distance) : 0 }
    })
  }

  /** Turns the base towards a position without moving it. */
  async turnTo (target) {
    await this.#fly(() => {
      const turn = wrapDegrees(yawTo(this.#pilot.position, target) - this.#pilot.yaw)
      return Math.abs(turn) < 0.1 ? null : { turn }
    })
  }

  /** Comes straight down until the base touches ground, water or lava. */
  async land () {
    await this.#fly(() => this.#pilot.landed() ? null : { rise: -this.#pilot.landingSpeed() })
  }

  /** Ends what the base is doing. The action that was running fails. */
  stop () { this.#steer?.cancel(new Error('Stopped')) }

  /** Steers until `next` returns null. It returns the input for each tick. */
  #fly (next) {
    this.#onBase()
    if (!this.driving) throw new Error("The bot isn't the base's driver")
    this.stop()
    return new Promise((resolve, reject) => {
      let best = null
      let idle = 0
      const finish = (settle, value) => {
        if (this.#steer === steer) this.#steer = null
        this.#bot.off('dismount', onLeft)
        this.#bot.off('end', onLeft)
        settle(value)
      }
      const onLeft = () => finish(reject, new Error('The bot is no longer on the base'))
      const steer = () => {
        const input = next()
        if (!input) return finish(resolve)
        if (this.electricity() <= 0) return finish(reject, new Error('The base is out of electricity'))
        const { position, yaw } = this.#pilot
        if (best && Math.hypot(position.x - best.x, position.y - best.y, position.z - best.z) < 1 && Math.abs(wrapDegrees(yaw - best.yaw)) < 1) {
          if (++idle > STUCK_TICKS) return finish(reject, new Error('The base is stuck'))
        } else {
          best = { ...position, yaw }
          idle = 0
        }
        return input
      }
      steer.cancel = error => finish(reject, error)
      this.#bot.once('dismount', onLeft)
      this.#bot.once('end', onLeft)
      this.#steer = steer
    })
  }

  #takeOver () {
    if (!this.ridden) return
    const speed = this.#context.config('ts_floatingbase-synced.toml')?.match(/^\s*turnSpeed\s*=\s*([\d.]+)/m)
    if (speed) this.#pilot.turnSpeed = Number(speed[1])
    this.#pilot.reset(this.ridden.position, 180 - this.ridden.yaw * 180 / Math.PI)
  }

  /** Moves the base if the bot drives it, and puts the bot in its seat. */
  #tick () {
    const base = this.ridden
    const pilot = this.#pilot
    if (this.driving) {
      pilot.tick(this.#steer?.() || {}, this.electricity() > 0)
      base.position.set(pilot.position.x, pilot.position.y, pilot.position.z)
      base.yaw = (180 - pilot.yaw) * Math.PI / 180
      this.#bot._client.write('vehicle_move', { ...pilot.position, yaw: pilot.yaw, pitch: 0, onGround: pilot.onGround })
    } else {
      pilot.reset(base.position, 180 - base.yaw * 180 / Math.PI)
    }
    const [front, up, side] = SEATS[this.#seat()]
    const angle = -pilot.yaw * Math.PI / 180 - Math.PI / 2
    const { position, velocity } = this.#bot.entity
    position.set(
      base.position.x + front * Math.cos(angle) + side * Math.sin(angle),
      base.position.y + up,
      base.position.z + side * Math.cos(angle) - front * Math.sin(angle))
    velocity.set(0, 0, 0)
    this.#bot.entity.onGround = false
  }

  /** The bot's seat: its place among the players on board. */
  #seat () {
    return Math.max(0, this.ridden.passengers.filter(({ type }) => type === 'player').indexOf(this.#bot.entity))
  }

  // ---- Rockets ----

  /** Fires a rocket at a position, and returns its entity. Needs an FB Sight, and a rocket in the base's rocket chest. */
  async fireAt (target) {
    this.#onBase()
    await this.#hold('ts:fb_sight')
    if (this.driving) await this.turnTo(target)
    const facing = this.#pilot.yaw + 90 * Math.sign(SEATS[this.#seat()][2])
    const angle = wrapDegrees(yawTo(this.#bot.entity.position, target) - facing)
    if (Math.abs(angle) > MAX_VIEW_ANGLE) throw new Error("The target is behind the bot's seat")
    await this.#bot.lookAt(new this.#context.Vec3(target.x, target.y, target.z), true)
    await this.#bot.waitForTicks(2) // the server takes the direction from the look it last got
    return this.#spawned(ROCKET, () => this.#context.send('ts_floatingbase:fire_rocket'), 'fire a rocket')
  }

  // ---- Control panel ----

  /** Opens the control panel of the base the bot is on. */
  async openPanel () {
    this.#onBase()
    return Panel.open(this.#bot, () => this.#context.send('ts_floatingbase:open_panel'))
  }

  // ---- Helpers ----

  #onBase () {
    if (!this.ridden) throw new Error("The bot isn't on a floating base")
    return this.ridden
  }

  async #hold (name) {
    const item = this.#bot.inventory.items().find(item => item.name === name)
    if (!item) throw new Error(`The bot has no ${name}`)
    await this.#bot.equip(item, 'hand')
  }

  #spawned (name, act, what) {
    return this.#context.expect({ what, act, event: 'entitySpawn', matches: entity => entity.name === name })
  }
}

module.exports = { name: 'floatingBase', create: (bot, context) => new FloatingBase(bot, context) }
