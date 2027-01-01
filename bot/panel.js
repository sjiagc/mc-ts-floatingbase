'use strict'

// The control panel of a floating base (FbPanelMenu). It shows one chest at a time.

const PANEL = 'ts_floatingbase:panel'

// FbPanelMenu: the chests' numbers, the only item some take, its data values, and its slots before the player's.
const CHESTS = { fuel: 0, rocket: 1 }
const FIRST_PLAYER_CHEST = 2
const PLAYER_CHESTS = 9
const ONLY_ITEM = { [CHESTS.fuel]: 'ts:fb_fuel', [CHESTS.rocket]: 'ts:fb_rocket' }
const DATA_SELECTED = 0
const DATA_FUEL = 1
const CHEST_SLOTS = 54
const PLAYER_SLOTS = 36

const TIMEOUT_TICKS = 60

class Panel {
  #bot
  #data = new Map()
  #window = null

  constructor (bot) { this.#bot = bot }

  /** Runs `request`, which asks the server for the panel, and returns it when it's open. */
  static async open (bot, request) {
    const panel = new Panel(bot)
    const onData = ({ windowId, property, value }) => {
      if (!panel.#window || windowId === panel.#window.id) panel.#data.set(property, value)
    }
    const onOpen = (window) => { if (window.type === PANEL) panel.#window = window }
    const stop = () => {
      bot._client.off('craft_progress_bar', onData)
      bot.off('windowOpen', onOpen)
      bot.off('windowClose', onClose)
    }
    const onClose = (window) => { if (window === panel.#window) stop() }
    bot._client.on('craft_progress_bar', onData)
    bot.on('windowOpen', onOpen)
    bot.on('windowClose', onClose)
    request()
    try {
      await panel.#until(() => panel.#window && panel.#data.has(DATA_SELECTED) && panel.#data.has(DATA_FUEL), "The control panel didn't open")
    } catch (error) {
      stop()
      throw error
    }
    return panel
  }

  /** FB Fuel in the fuel chest, whichever chest is shown. */
  get fuelCount () { return this.#data.get(DATA_FUEL) }

  /** The items in the chest that's shown. */
  items () { return this.#window.slots.slice(0, CHEST_SLOTS).filter(Boolean) }

  /** Shows a chest: 'fuel' or 'rocket' of the base, or 1 to 9 of the bot's own. */
  async select (chest) {
    const isOwn = Number.isInteger(chest) && chest >= 1 && chest <= PLAYER_CHESTS
    const id = isOwn ? FIRST_PLAYER_CHEST + chest - 1 : CHESTS[chest]
    if (id === undefined) throw new Error(`Not a chest: ${chest}`)
    if (this.#data.get(DATA_SELECTED) === id) return
    this.#bot._client.write('enchant_item', { windowId: this.#window.id, enchantment: id }) // any menu's button click
    // The server sends the chest's slots first, then this.
    await this.#until(() => this.#data.get(DATA_SELECTED) === id, `The panel didn't show chest ${chest}`)
  }

  /** Moves items from the bot's inventory into the chest that's shown. */
  async deposit (name, count) {
    const only = ONLY_ITEM[this.#data.get(DATA_SELECTED)]
    if (only && only !== name) throw new Error(`This chest only takes ${only}`)
    await this.#transfer(name, count, CHEST_SLOTS, CHEST_SLOTS + PLAYER_SLOTS, 0, CHEST_SLOTS)
  }

  /** Moves items from the chest that's shown into the bot's inventory. */
  async withdraw (name, count) {
    await this.#transfer(name, count, 0, CHEST_SLOTS, CHEST_SLOTS, CHEST_SLOTS + PLAYER_SLOTS)
  }

  close () { this.#bot.closeWindow(this.#window) }

  async #transfer (name, count, sourceStart, sourceEnd, destStart, destEnd) {
    const item = this.#bot.registry.itemsByName[name]
    if (!item) throw new Error(`There is no item ${name}`)
    await this.#bot.transfer({ window: this.#window, itemType: item.id, metadata: null, count, sourceStart, sourceEnd, destStart, destEnd })
  }

  async #until (condition, problem) {
    for (let tick = 0; !condition(); ++tick) {
      if (tick >= TIMEOUT_TICKS) throw new Error(problem)
      await this.#bot.waitForTicks(1)
    }
  }
}

module.exports = { Panel }
