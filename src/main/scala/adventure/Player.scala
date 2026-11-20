package main.scala.adventure

import javax.swing.plaf.metal.MetalBorders.MenuItemBorder
import scala.io.Source
import scala.collection.mutable.{Buffer, Map}

/* A `Player` object represents a player character controlled by the real-life user
   of the program.

   A player object’s state is mutable: the player’s location and possessions can change,
   for instance.*/
class Player(startingArea: Area):

  private var currentLocation = startingArea        // gatherer: changes in relation to the previous location
  private var quitCommandGiven = false              // one-way flag
  private val playerInventory = Map[String, Item]()

  // Determines if the player has indicated a desire to quit the game.
  def hasQuit = this.quitCommandGiven

  // Returns the player’s current location.
  def location = this.currentLocation

  def has(itemName: String) = this.playerInventory.contains(itemName)

  def itemExists(name: String) = this.location.allItems.contains(name) || has(name)

  // Picks up an item.
  def get(itemName: String) =
    if location.allItems.nonEmpty then
      if location.containsItem(itemName) then
        if location.allItems(itemName).canBePickedUp then
          val itemToAdd = location.removeItem(itemName)
          if itemName == "decorated window" then
            this.playerInventory += ("glass pane" -> Item("glass pane", "The red glass pane from the decorated window. It looks strange in the light.", true))
            "You pick up the red glass pane from the decorated window."
          else
            itemToAdd.foreach( item => this.playerInventory += item.name -> item )
            "You pick up the " + itemName + "."
        else "Can't pick that up."
      else "There is no " + itemName + " here to pick up."
    else "There's nothing here to pick up."

  // Drops an item.
  def drop(itemName: String) =
    if has(itemName) then
      val itemToRemove = this.playerInventory.remove(itemName)
      itemToRemove.foreach(location.addItem)
      "You drop the " + itemName +"."
    else "You don't have that!"

  // Returns a description of the player's inventory.
  def inventory =
    if this.playerInventory.nonEmpty then
      "You are carrying:\n" + this.playerInventory.keys.mkString("\n")
    else "You are empty-handed."

  // Returns a detailed description of an item or current room.
  def examine(itemName: String) =
    if has(itemName) then
      this.playerInventory(itemName).beenInspected = true
      "You look closely at the " + itemName + ":\n\n" +
      this.playerInventory(itemName).description
    else if location.containsItem(itemName) then
      this.location.allItems(itemName).beenInspected = true
      "You look closely at the " + itemName + ":\n\n" +
      this.location.allItems(itemName).description

    else "If you want to examine something, you need to pick it up first or make sure you're in the room the item is in."

  // Combines two items if possible.
  def use(commandText: String) =
      if commandText.contains(" with ") then
        val onlyItems = commandText.split(" with ")
        val item1 = onlyItems.head
        val item2 = onlyItems.last

        if has(item1) && itemExists(item2) && playerInventory(item1).usableWith(item2) then
          val item3 = playerInventory(item1).useResult(item2)
          item3 match
            case Some(newItem) =>
              this.playerInventory.remove(item1)
              if location.allItems.contains(item2) then
                location.removeItem(item2)
                location.addItem(newItem)
              else
                this.playerInventory.remove(item2)
                this.playerInventory += newItem.name -> newItem
              s"Successfully combined $item1 with $item2 to make ${newItem.name}."
            case None => "Those items don't seem to combine."
        else if item1 == "candle" && item2 == "matches" || item2 == "candle" && item1 == "matches" then
          "I think I should find something to hold the candle first."
        else s"Couldn't combine $item1 with $item2."
      else "Unknown command."

  // Attempts to open a lock.
  def open(target: String) =
    val code = Some(target)
    if this.location.containsItem(target) then
      this.location.allItems(target) match
        case target: Lock =>
          if !target.isOpen && code.contains(target.code) then
            target.isOpen = true
            "The lock opened."
          else "The lock did not open."
        case _ => ""
    else ""

  // Returns a list of usable commands with explanations.
  def help =
    "List of commands: \n" +
      "ENTER: Type enter followed by the location you wan't to go to. e.g. 'Enter hall'.\n" +
      "EXAMINE: Examines an item in your inventory or the room. e.g. 'Examine bread'\n" +
      "GET: Picks up an item if the item is available. e.g. 'Get bread'\n" +
      "DROP: Drops an item from your inventory. e.g. 'Drop bread'\n" +
      "INVENTORY: Returns list of items in your inventory.\n" +
      "USE: Uses an item from your inventory with another or an item in the room. e.g. 'Use bread with toaster'\n" +
      "OPEN: Tries to open a lock. e.g. 'Open door lock'\n" +
      "QUIT: Quits the game. \n" +
      "HELP: Returns a list of all commads."


  /* Attempts to move the player in the given direction. This is successful if there
     is an exit from the player’s current location towards the direction name. Returns
     a description of the result: "You go DIRECTION." or "You can't go DIRECTION." */
  def enter(direction: String) =
    val destination = this.location.neighbor(direction)
    if destination.isDefined then
      direction match
        case "downstairs" | "upstairs" =>
          this.currentLocation = destination.getOrElse(this.currentLocation)
          s"You go $direction."
        case "hidden passage" =>
          val endMessage = Source.fromResource("endMessage.txt").mkString
          if this.has("lit lantern") then
            this.currentLocation = destination.getOrElse(this.currentLocation)
            "You enter the hidden passage.\n\n" + endMessage
          else
            "No way, I'm not going there without a light source."
        case _ =>
          this.currentLocation = destination.getOrElse(this.currentLocation)
          s"You enter the $direction."
    else s"You can't go to the $direction."

  /* Signals that the player wants to quit the game. Returns a description of what happened
     within the game as a result (which is the empty string, in this case). */
  def quit() =
    this.quitCommandGiven = true
    ""

  // Returns a brief description of the player’s state, for debugging purposes.
  override def toString = "Now at: " + this.location.name

end Player

