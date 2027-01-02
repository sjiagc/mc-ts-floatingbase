// The control panel of a floating base (FbPanelMenu). It shows one chest at a time.

import type { Bot, Item } from 'mc-ts-bot'

type Window = NonNullable<Bot['currentWindow']>
/** The base's fuel, rocket or misc chest, or 1 to 9 of the bot's own. */
export type Chest = 'fuel' | 'rocket' | 'misc' | number

const PANEL = 'ts_floatingbase:panel'

// FbPanelMenu: the chests' numbers, the only item some take, its data values, and its slots before the player's.
const CHESTS = { fuel: 0, rocket: 1, misc: 2 }
const FIRST_PLAYER_CHEST = 3
const PLAYER_CHESTS = 9
const ONLY_ITEM: Record<number, string> = { [CHESTS.fuel]: 'ts:fb_fuel', [CHESTS.rocket]: 'ts:fb_rocket' }
const DATA_SELECTED = 0
const DATA_FUEL = 1
const CHEST_SLOTS = 54
const PLAYER_SLOTS = 36

const TIMEOUT_TICKS = 60

export class Panel {
  #bot: Bot
  #data = new Map<number, number>()
  #openWindow: Window | null = null

  constructor (bot: Bot) { this.#bot = bot }

  /** Runs `request`, which asks the server for the panel, and returns it when it's open. */
  static async open (bot: Bot, request: () => void): Promise<Panel> {
    const panel = new Panel(bot)
    const onData = ({ windowId, property, value }: { windowId: number, property: number, value: number }) => {
      if (!panel.#openWindow || windowId === panel.#openWindow.id) panel.#data.set(property, value)
    }
    const onOpen = (window: Window) => { if (window.type === PANEL) panel.#openWindow = window }
    const stop = () => {
      bot._client.off('craft_progress_bar', onData)
      bot.off('windowOpen', onOpen)
      bot.off('windowClose', onClose)
    }
    const onClose = (window: Window) => { if (window === panel.#openWindow) stop() }
    bot._client.on('craft_progress_bar', onData)
    bot.on('windowOpen', onOpen)
    bot.on('windowClose', onClose)
    request()
    try {
      await panel.#until(() => panel.#openWindow !== null && panel.#data.has(DATA_SELECTED) && panel.#data.has(DATA_FUEL), "The control panel didn't open")
    } catch (error) {
      stop()
      throw error
    }
    return panel
  }

  /** FB Fuel in the fuel chest, whichever chest is shown. */
  get fuelCount (): number { return this.#data.get(DATA_FUEL) ?? 0 }

  get #window (): Window {
    if (!this.#openWindow) throw new Error("The control panel isn't open")
    return this.#openWindow
  }

  /** The items in the chest that's shown. */
  items (): Item[] { return this.#window.slots.slice(0, CHEST_SLOTS).filter(item => item !== null) }

  /** Shows a chest: 'fuel', 'rocket' or 'misc' of the base, or 1 to 9 of the bot's own. */
  async select (chest: Chest): Promise<void> {
    const isOwn = typeof chest === 'number' && Number.isInteger(chest) && chest >= 1 && chest <= PLAYER_CHESTS
    const id = isOwn ? FIRST_PLAYER_CHEST + chest - 1 : CHESTS[chest as keyof typeof CHESTS]
    if (id === undefined) throw new Error(`Not a chest: ${chest}`)
    if (this.#data.get(DATA_SELECTED) === id) return
    this.#bot._client.write('enchant_item', { windowId: this.#window.id, enchantment: id }) // any menu's button click
    // The server sends the chest's slots first, then this.
    await this.#until(() => this.#data.get(DATA_SELECTED) === id, `The panel didn't show chest ${chest}`)
  }

  /** Moves items from the bot's inventory into the chest that's shown. */
  async deposit (name: string, count: number): Promise<void> {
    const only = ONLY_ITEM[this.#data.get(DATA_SELECTED) ?? -1]
    if (only && only !== name) throw new Error(`This chest only takes ${only}`)
    await this.#transfer(name, count, CHEST_SLOTS, CHEST_SLOTS + PLAYER_SLOTS, 0, CHEST_SLOTS)
  }

  /** Moves items from the chest that's shown into the bot's inventory. */
  async withdraw (name: string, count: number): Promise<void> {
    await this.#transfer(name, count, 0, CHEST_SLOTS, CHEST_SLOTS, CHEST_SLOTS + PLAYER_SLOTS)
  }

  close (): void { this.#bot.closeWindow(this.#window) }

  async #transfer (name: string, count: number, sourceStart: number, sourceEnd: number, destStart: number, destEnd: number): Promise<void> {
    const item = this.#bot.registry.itemsByName[name]
    if (!item) throw new Error(`There is no item ${name}`)
    await this.#bot.transfer({ window: this.#window, itemType: item.id, metadata: null, count, sourceStart, sourceEnd, destStart, destEnd })
  }

  async #until (condition: () => boolean, problem: string): Promise<void> {
    for (let tick = 0; !condition(); ++tick) {
      if (tick >= TIMEOUT_TICKS) throw new Error(problem)
      await this.#bot.waitForTicks(1)
    }
  }
}
