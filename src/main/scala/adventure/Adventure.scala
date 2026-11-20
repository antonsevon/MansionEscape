package main.scala.adventure

import main.scala.adventure.Action
import main.scala.adventure.{Item, Lock}

import scala.io.Source


/* The class `Adventure` represents text adventure games. An adventure consists of a player and
   a number of areas that make up the game world. It provides methods for playing the game one
   turn at a time and for checking the state of the game. */
class Adventure:

  // The name of the game
  val title = "Mansion Escape"

  private var hasStarted = false
  def isRunning = this.hasStarted

  private val downstairsHall  = Area("Downstairs hall", "A wide, quiet hall with a grand staircase and four doorways. An old stone statue stands against the wall.")
  private val kitchen         = Area("Kitchen", "A cold kitchen. Dust covers every counter. Pots are left mid-use, like someone stepped away and never came back. The air smells faintly of dried herbs.")
  private val diningRoom      = Area("Dining room", "A long dining table fills the room. Dusty plates and glasses are still set out, as if waiting for someone.")
  private val portraitGallery = Area("Portrait gallery", "A room covered by old family portraits. Most of the faces look stern, some sad. A few frames are cracked, like someone tried to pull them down. I don’t feel welcome here.")
  private val conservatory    = Area("Conservatory", "A light room with filled with dead plants. A broken and half-finished stained-glass piece lies on a workbench.")

  private val upstairsHall    = Area("Upstairs hall", "A dim hall with creaking floorboards and doors leading to the upper rooms.")
  private val study           = Area("Study", "A small study with crowded bookshelves and an old desk. Papers lie everywhere.")
  private val oratory         = Area("Oratory", "A quiet room filled with small portraits of Adelaide Ermengard Mortis. A pulpit stands in the center.\nThe room seems to be a shrine dedicated to Adelaine.")
  private val attic           = Area("Attic", "A dusty attic full of crates, old toys, and covered furniture.")

  private val cellar          = Area("Cellar", "A damp cellar with stone walls and a stone fireplace that looks out of place down here.")
  private val hiddenPassage   = Area("hidden passage", "A narrow, dark corridor hidden behind the fireplace.")
  private val destination = hiddenPassage

  // Available directions
  downstairsHall.setNeighbors(Vector(
    "kitchen"          -> kitchen,
    "dining room"      -> diningRoom,
    "portrait gallery" -> portraitGallery,
    "conservatory"     -> conservatory,
    "upstairs"         -> upstairsHall))
  kitchen.setNeighbors(Vector(
    "dining room"      -> diningRoom,
    "hall"             -> downstairsHall))
  diningRoom.setNeighbors(Vector(
    "kitchen"          -> kitchen,
    "hall"             -> downstairsHall))
  portraitGallery.setNeighbors(Vector(
    "hall"             -> downstairsHall))
  conservatory.setNeighbors(Vector(
    "hall"             -> downstairsHall))

  upstairsHall.setNeighbors(Vector(
    "study"            -> study,
    "attic"            -> attic,
    "downstairs"       -> downstairsHall))
  study.setNeighbors(Vector(
    "hall"             -> upstairsHall))
  oratory.setNeighbors(Vector(
    "hall"             -> upstairsHall))
  attic.setNeighbors(Vector(
    "hall"             -> upstairsHall))

  cellar.setNeighbors(Vector(
    "hall"             -> downstairsHall))

  // Items:

  // Pics:
  val prayerBenchPic = Source.fromResource("prayerBench.txt").mkString
  val partialNameplatePic = Source.fromResource("brokenNameplate.txt").mkString
  val cupboardPic = Source.fromResource("cupboard.txt").mkString
  val pulpitPic = Source.fromResource("pulpit.txt").mkString
  val crestPic = Source.fromResource("crest.txt").mkString
  val oldManPic = Source.fromResource("oldManPainting.txt").mkString
  val rippedPortraitPic = Source.fromResource("rippedPortrait.txt").mkString
  val bridePic = Source.fromResource("bridePortrait.txt").mkString
  val statuePic = Source.fromResource("statuePic.txt").mkString
  val deadPlantPic = Source.fromResource("deadPlant.txt").mkString
  val decoratedWindowPic = Source.fromResource("window.txt").mkString
  val fireplacePic = Source.fromResource("fireplace.txt").mkString
  val lockedDoorPic = Source.fromResource("lockedDoor.txt").mkString
  val statueLockPic = Source.fromResource("statueLock.txt").mkString

  // Downstairs hall
  val statue = Item("statue", "It's a stone statue of some winged creature. I can't tell if it's meant to be a guardian or something else.\nFour letter disks are built into the pedestal.\n\n" + statuePic, false)
  val statueLock: Item = Lock("statue lock", "Four stone wheels sit tight in the statue’s base. Unlike rest of the house, they look as if still in use.\nI can turn them to form a word. Whatever the right one is, it must mean something to this place.\n\n" + statueLockPic, "FERA", "The statue moves over revealing a dark stairway downwards.") // The Latin word fera is an inflected form of the adjective ferus, meaning "wild," "fierce," or "savage"

  this.downstairsHall.addItem(statue)

  // The portrait gallery
  val oldManPainting = Item("portrait of man", "A portrait of a stern old man. His eyes follow me no matter where I stand. The nameplate says: A.A.M. — Alastair Adalberht Mortis. He doesn’t look friendly.\n\n" + oldManPic, false)
  val rippedPortrait = Item("ripped portrait", "This portrait has been torn nearly in half. I can still read the name: E.A.M. — Eleanor Agatha Mortis.\n\n" + rippedPortraitPic, false)
  val bridePortrait = Item("portrait of bride", "It's a portrait of a bride. She’s looking wistfully off to the side. The nameplate is broken in two.\n\n" + bridePic, false)
  val partialNameplate = Item("fractured nameplate", "A fractured nameplate. It belongs to the bride’s portrait. I wonder if I could find the other half somewhere.\n\n" + partialNameplatePic, false)

  this.portraitGallery.addItem(oldManPainting)
  this.portraitGallery.addItem(rippedPortrait)
  this.portraitGallery.addItem(bridePortrait)

  //Conservatory
  val deadPlant = Item("dead plant", "A dead plant sits in a cracked pot. The soil is completely dry. No one has tried to care for this in a long time.\n\n" + deadPlantPic, false)
  val decoratedWindow = Item("decorated window", "A half-finished stained-glass window lies on the workbench. The red center pane catches the light in a strange way.\n\n" + decoratedWindowPic, true)

  conservatory.addItem(deadPlant)
  conservatory.addItem(decoratedWindow)

  // The attic
  val lantern = Item("lantern", "It's an old lantern. It’s empty inside — the candle’s missing.", true)
  val sketchbook = Item("sketchbook", "It's a child’s sketchbook. There's a drawing of a woman standing between tall shapes. The shapes look… almost human, with too many limbs.", true)

  this.attic.addItem(lantern)
  this.attic.addItem(sketchbook)

  // The kitchen
  val recipeText = Source.fromResource("recipeText.txt").mkString
  val recipe = Item("recipe", "It's an old recipe for mushroom stew.\n\nMushroom stew: \n" + recipeText + "\n\nThat's a weird recipe.", true)
  val matches = Item("matches", "A small box of matches. There's only one left. I’ll have to use it carefully.", true)

  this.kitchen.addItem(recipe)
  this.kitchen.addItem(matches)

  // The dining room
  val cupboard = Item("cupboard", "I open the old-looking wooden cupboard. There's a ripped page, a diary and a candle inside.\n\n" + cupboardPic, false)
  val diary = Item("diary", "It's a leather-bound diary. One of the pages reads:\nAdelaide didn’t cry in the circle. She only asked why the stars looked wrong.\n\nI think I should put this away.", true)
  val candle = Item("candle", "It's a thick wax candle. It looks like it’s never been lit.", true)
  val rippedPage = Item("ripped page", "A torn page. Only half of the writing is here. I should try to find the other half before I jump to conclusions.", true)

  this.diningRoom.addItem(cupboard)

  // The upstairs hall
  val lockedDoor = Item("locked door", "A heavy wooden door with a letter lock. A small plaque above it reads: \n‘For the bride the dark demanded.’ I’m not sure what that means… yet.\n\n" + lockedDoorPic, false)
  val doorLock = Lock("door lock", "It's a letter-lock with a three letter combination.", "AEM", "")

  upstairsHall.addItem(lockedDoor)

  // The oratory
  val prayerBench = Item("prayer bench", "A simple prayer bench. The varnish is worn out from years of use. Someone spent a lot of time here.\n\n" + prayerBenchPic, false)
  val pulpit = Item("pulpit", "It's a wooden pulpit with an open prayer book on it. One of the pages has been torn out. It feels intentional.\n\n" + pulpitPic, false)
  val prayerBook = Item("prayer book", "A small prayer book. The missing page is obvious — it was ripped out with force. Whatever was on that page, someone didn’t want it found easily.", true)
  val hymnalPage = Item("hymnal page", "A loose page from an old hymnal. The notes aren’t like any music I know. The lyrics mention ‘the Untamed Guest’ coming at dusk.", true)

  this.oratory.addItem(prayerBench)
  this.oratory.addItem(pulpit)
  this.oratory.addItem(hymnalPage)

  // The study
  val letterText = Source.fromResource("letterUnsolved.txt").mkString
  val letter = Item("letter", "A handwritten letter sealed with the Mortis family crest — some kind of horned creature. The letter reads: \n\n" + letterText, true)
  val note = Item("note", "It's a note that reads: And only through the lens blood, did we see the true meaning.", true)
  val crest = Item("crest", "It's a large version of the Mortis family crest hanging on the wall.\n\n" + crestPic, false)

  this.study.addItem(letter)
  this.study.addItem(note)
  this.study.addItem(crest)

  // The cellar
  val fireplace = Item("fireplace", "An ornate stone fireplace built into the cellar wall. \nThat’s strange enough on its own, but it also has a letter wheel lock, just like the statue upstairs.\n\n" + fireplacePic, false)
  val fireplaceLock = Lock("fireplace lock", "There are five stone wheels with letters carved in them imbedded in the fireplace. I wonder what the combination could be.", "PSWRD", "The fireplace moves over revealing a long and narrow hallway.")
  val brokenNameplate2 = Item("broken nameplate", "A fractured nameplate. Most letters are worn away, but the few I can read match the style of the portrait room nameplates.", true)

  this.cellar.addItem(fireplace)
  this.cellar.addItem(brokenNameplate2)

  // The character that the player controls in the game.
  val player = Player(downstairsHall)


  def updateWorld() =
    // Updates for the downstairs hall
    if downstairsHall.containsItem("statue") && downstairsHall.allItems("statue").beenInspected && !downstairsHall.containsItem("statue lock") then // Updates the lock
      downstairsHall.addItem(statueLock)

    if downstairsHall.containsItem("statue lock") && downstairsHall.allItems("statue lock").isOpen then
      this.downstairsHall.setNeighbor("cellar", cellar)
      this.downstairsHall.removeItem("statue")
      this.downstairsHall.removeItem("statue lock")

    // Updates the oratory
    if oratory.allItems("pulpit").beenInspected && !this.player.itemExists("prayer book") && !this.player.itemExists("complete prayer book") then
      oratory.addItem(prayerBook)

    // Updates the upstairs hall
    if upstairsHall.containsItem("locked door") && upstairsHall.allItems("locked door").beenInspected && !upstairsHall.containsItem("door lock") then
      upstairsHall.addItem(doorLock)

    if upstairsHall.containsItem("door lock") && upstairsHall.allItems("door lock").isOpen then
      this.upstairsHall.setNeighbor("oratory", oratory)
      this.upstairsHall.removeItem("locked door")
      this.upstairsHall.removeItem("door lock")

    // Updates the portrait gallery
    if portraitGallery.allItems("portrait of bride").beenInspected && !this.player.itemExists("nameplate") then
      portraitGallery.addItem(partialNameplate)

    if this.player.itemExists("nameplate") then
      portraitGallery.removeItem("fractured nameplate")

    // Dining room
    if diningRoom.containsItem("cupboard") && diningRoom.allItems("cupboard").beenInspected && !diningRoom.containsItem("ripped page") && !diningRoom.containsItem("diary") && !diningRoom.containsItem("candle") then
      diningRoom.addItem(diary)
      diningRoom.addItem(rippedPage)
      diningRoom.addItem(candle)

    if this.player.itemExists("diary") then
      diningRoom.removeItem("cupboard")

    // The cellar
    if cellar.containsItem("fireplace") && cellar.allItems("fireplace").beenInspected && !cellar.containsItem("fireplace lock") then
      cellar.addItem(fireplaceLock)

    if cellar.containsItem("fireplace lock") && cellar.allItems("fireplace lock").isOpen && fireplace.beenInspected then
      this.cellar.removeItem("fireplace")
      this.cellar.removeItem("fireplace lock")
      this.cellar.setNeighbor("hidden passage", hiddenPassage)


  // Determines if the adventure is complete, that is, if the player has won.
  def isComplete =
    this.player.location == this.destination && this.player.has("lit lantern")

  // Determines whether the player has won, lost, or quit, thereby ending the game.
  def isOver = this.isComplete || this.player.hasQuit

  // Returns a message that is to be displayed to the player at the beginning of the game.
  def titleScreen =
    Source.fromResource("mainTitleArt.txt").mkString

  /* Returns a message that is to be displayed to the player at the end of the game. The message
     will be different depending on whether the player has completed their quest. */
  def goodbyeMessage =
    if this.isComplete then
      "Congratulations. You win the game."
    else  // game over due to player quitting
      "Quitter!"

  var codeForLock: Option[Lock] = None
  /* Plays a turn by executing the given in-game command, such as “go west”. Returns a textual
     report of what happened, or an error message if the command was unknown. In the latter
     case, no turns elapse. */
  def playTurn(command: String): String =
    val commandSplit = command.trim.split(" ", 2)
    val verb = commandSplit.head
    val target = if commandSplit.length > 1 then commandSplit(1).trim else ""

    // Waiting for lock code
    if codeForLock.isDefined then
      codeForLock match
        case Some(thisLock) =>
          codeForLock = None
          val enteredCode = command.trim.toUpperCase

          if thisLock.getCode.forall(_ == enteredCode) then
            thisLock.isOpen = true
            updateWorld()
            "The lock clicks open!\n\n" + thisLock.openMessage
          else
            "Hmm, the code seems wrong."
        case None =>
          "You’re not trying to open any lock right now."

    // Normal command flow
    else
      val action = Action(command)
      val outcomeReport = action.execute(this.player)

      if verb == "open" then
        this.player.location.allItems(target) match // TODO: Korvaa get
          case lock: Lock =>
            codeForLock = Some(lock)
            return "Enter the code for the lock:"
          case _ =>
            return s"You can’t open the $target."

      if verb == "start" then
        hasStarted = true

      if outcomeReport.isDefined then
        updateWorld()

      outcomeReport.getOrElse(s"""Unknown command: "$command".""")

end Adventure

