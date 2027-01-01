'use strict'

// An example script for mc-ts-bot: the bot's owner (`owner` in the bot's entry in the configuration) flies it by chat.

const commands = {
  board: ({ floatingBase }) => floatingBase.board(),
  fly: async ({ floatingBase }, x, y, z) => {
    const target = { x: Number(x), y: Number(y), z: Number(z) }
    if (!Object.values(target).every(Number.isFinite)) throw new Error('Say !fly <x> <y> <z>')
    await floatingBase.flyTo(target)
  },
  land: ({ floatingBase }) => floatingBase.land(),
  stop: ({ floatingBase }) => floatingBase.stop(),
  off: ({ floatingBase }) => floatingBase.getOff()
}

module.exports = (bot, { owner }) => {
  bot.on('chat', async (username, message) => {
    const [name, ...args] = message.slice(1).trim().split(/\s+/)
    if (username !== owner || !message.startsWith('!') || !Object.hasOwn(commands, name)) return
    try {
      await commands[name](bot, ...args)
      bot.chat(`Done: ${name}`)
    } catch (error) {
      bot.chat(error.message)
    }
  })
}
