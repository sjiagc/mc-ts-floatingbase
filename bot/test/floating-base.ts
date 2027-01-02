// Tests of this bot plugin, run by mc-ts-bot: `npm run test-plugin -- <this mod>/bot`. See doc/spec/bot.md.

import assert from 'node:assert/strict'
import path from 'node:path'
import type { Entity, Item } from 'mc-ts-bot'
import type { Kit, PluginTest } from 'mc-ts-bot/test/harness/kit.ts'
import type {} from '../actions.ts'

const PLUGIN = path.join(import.meta.dirname, '..')

export default (kit: Kit, test: PluginTest): void => {
  const { FLOOR, GROUND, Vec3, server } = kit

  /** Places a base 4 blocks from the bot, gets on and fills its fuel chest. */
  async function fuelledBase (fuel: number): Promise<Entity> {
    const { floatingBase } = kit.bot
    const base = await floatingBase.place(kit.block(0, GROUND, 4))
    await floatingBase.board(base)
    const panel = await floatingBase.openPanel()
    await panel.deposit('ts:fb_fuel', fuel)
    panel.close()
    await kit.settle()
    return base
  }

  const positionOnServer = async () => (await kit.data('entity @e[type=ts:fb,limit=1]', 'Pos')).match(/-?[\d.]+/g)?.map(Number) ?? []

  test('BT-2: fuel, flight, a rocket, landing', async () => {
    await kit.field('ts:fb', 'ts:fb_fuel 32', 'ts:fb_rocket 8', 'ts:fb_sight')
    const { bot } = kit
    const fb = bot.floatingBase
    await assert.rejects(async () => fb.openPanel(), /isn't on a floating base/)
    const base = await fb.place(kit.block(0, GROUND, 4))
    assert.equal(fb.nearest(), base)
    await fb.board(base)
    assert.ok(fb.driving)
    await assert.rejects(fb.flyTo({ x: 0, y: FLOOR + 10, z: 0 }), /out of electricity/)

    const panel = await fb.openPanel()
    await assert.rejects(panel.deposit('ts:fb_rocket', 1), /only takes ts:fb_fuel/)
    await panel.deposit('ts:fb_fuel', 20)
    await kit.settle()
    assert.ok(fb.electricity() > 0)
    assert.equal(panel.fuelCount, 16, 'the base burns 4 at once')
    panel.close()
    await assert.rejects(fb.fireAt(new Vec3(0, FLOOR, 30)), /Couldn't fire a rocket: .*rocket/i)

    const rockets = await fb.openPanel()
    await rockets.select('rocket')
    await rockets.deposit('ts:fb_rocket', 5)
    await rockets.select(3)
    assert.deepEqual(rockets.items(), [])
    await rockets.select('rocket')
    await rockets.withdraw('ts:fb_rocket', 1)
    await kit.settle()
    assert.deepEqual(rockets.items().map(({ name, count }) => [name, count]), [['ts:fb_rocket', 4]])
    await rockets.select('misc')
    await rockets.deposit('ts:fb_rocket', 1)
    await kit.settle()
    assert.deepEqual(rockets.items().map(({ name, count }) => [name, count]), [['ts:fb_rocket', 1]])
    rockets.close()

    await server.command(`fill 4 ${FLOOR} 14 12 ${FLOOR + 12} 15 stone`) // a wall in the way
    await kit.settle()
    await fb.flyTo({ x: 8, y: FLOOR + 8, z: 28 })
    await kit.settle()
    const [x, y, z] = await positionOnServer()
    assert.ok(Math.hypot(x - 8, z - 28) < 1 && Math.abs(y - FLOOR - 8) < 0.2, `the base is at ${x} ${y} ${z}`)

    const flight = fb.flyTo({ x: 8, y: FLOOR + 8, z: -100 })
    fb.stop()
    await assert.rejects(flight, /Stopped/)

    await server.command(`fill 4 ${FLOOR} 14 12 ${FLOOR + 12} 15 air`)
    await server.command(`setblock 8 ${FLOOR + 5} 5 gold_block`)
    await kit.settle()
    await fb.fireAt(new Vec3(8.5, FLOOR + 5.5, 5.5))
    await bot.waitForTicks(40)
    assert.equal(kit.block(8, FLOOR + 5, 5).name, 'air')

    await fb.land()
    await fb.getOff()
    assert.equal(fb.ridden, null)
  })

  test('BT-3, BT-4: what fails, tickets, and the item of a shrunk base', async () => {
    await kit.field('ts:fb', 'ts:fb_fuel 32', 'ts:fb_shrink_ray', 'ts:fb_ticket 3')
    const { bot } = kit
    const fb = bot.floatingBase
    const base = await fuelledBase(8)
    await fb.flyTo({ x: 0, y: FLOOR + 6, z: 10 })
    await assert.rejects(fb.getOff(), /Couldn't get off the base/)
    await fb.land()
    await fb.getOff()
    await kit.settle()

    const { x, z } = bot.entity.position
    await server.command(`summon pig ${x + 1} ${FLOOR} ${z + 1} {NoAI:1b}`)
    await kit.settle()
    const pig = bot.nearestEntity(({ name }) => name === 'pig')
    assert.ok(pig)
    await fb.useTicket(pig)
    assert.equal(pig.vehicle, base)
    await assert.rejects(fb.shrink(base), /Can't shrink/)
    await server.command('kill @e[type=pig]')
    await bot.waitForTicks(25)

    const dropped = new Promise<Item>(resolve => bot.on('itemDrop', entity => {
      const item = entity.getDroppedItem()
      if (item?.name === 'ts:fb') resolve(item)
    }))
    await fb.shrink(base)
    const item = await dropped
    assert.ok(item.components.some(({ type }: { type: string }) => type === 'ts_floatingbase:stored_base'))
  })

  test('BT-5: on water, with a passenger', async () => {
    await kit.field('ts:fb', 'ts:fb_fuel 32', 'ts:fb_sight')
    const { bot } = kit
    const fb = bot.floatingBase
    await server.command(`fill -12 ${GROUND - 1} 8 12 ${GROUND} 32 water`)
    await kit.settle()
    await fuelledBase(32)
    const passenger = await kit.join('Passenger')
    try {
      await server.command('ride Passenger mount @e[type=ts:fb,limit=1]', /started riding/)
      await kit.settle()
      assert.ok(passenger.floatingBase.ridden)
      assert.equal(passenger.floatingBase.driving, false)
      await assert.rejects(async () => passenger.floatingBase.turnTo({ x: 0, z: 0 }), /isn't the base's driver/)

      await fb.flyTo({ x: 0, y: FLOOR + 5, z: 20 })
      await fb.land()
      await bot.waitForTicks(20)
      const [, y] = await positionOnServer()
      assert.ok(y < FLOOR && y > GROUND - 1, `the base floats at ${y}`)
      assert.ok(passenger.entity.position.distanceTo(bot.entity.position) < 3, 'the passenger came along')
      await fb.getOff()
      await kit.settle()
      assert.ok(passenger.floatingBase.driving, 'the passenger drives now')
      await passenger.floatingBase.turnTo({ x: 100, z: 20 })
    } finally {
      passenger.quit()
    }
  })

  test('BT-6: a bot without this plugin is told what it lacks', async () => {
    const { mods } = kit
    const bot = kit.create('Lone', { mods: mods.filter(folder => path.resolve(folder) !== PLUGIN) })
    const left = new Promise(resolve => bot.once('end', resolve))
    const error = await new Promise<Error>(resolve => bot.once('error', resolve))
    bot.on('error', () => {}) // the server closes the connection too
    await left
    for (const channel of ['open_panel', 'get_off', 'fire_rocket']) assert.match(error.message, new RegExp(`ts_floatingbase:${channel}`))
  })
}
