package main.scala.adventure

import main.scala.adventure.{Item, Lock}
import scala.io.Source

/* The class `Item` represents items in a text adventure game. Each item has a name
   and a longer description. (In later versions of the adventure game, items may
   have other features as well.)*/
class Item(val name: String, val description: String, val canBePickedUp: Boolean):

  var isOpen = false

  var beenInspected = false

  // Returns a short textual representation of the item (its name, that is).
  override def toString = this.name

  // All items this one is combinable with.
  def usableWith(another: String) =
    this.name match
      case "complete prayer book" => another == "glass pane"
      case "glass pane" => another == "complete prayer book"
      case "broken nameplate" => another == "fractured nameplate"
      case "fractured nameplate" => another == "broken nameplate"
      case "prayer book" => another == "ripped page"
      case "ripped page" => another == "prayer book"
      case "candle" => another == "lantern"
      case "lantern" => another == "candle"
      case "working lantern" => another == "matches"
      case "matches" => another == "working lantern"
      case _  => false

  def useResult(another: String): Option[Item] =
    this.name -> another match
      case "prayer book" -> "ripped page" | "ripped page" -> "prayer book" =>
        Some(Item("complete prayer book", "The prayer book with the missing page placed in it. The page is now complete, but it's filled with unintelligible red scribbles.\n\nWhat kind of prayer book is this?", true))
      case "complete prayer book" -> "glass pane" | "glass pane" -> "complete prayer book" =>
        Some(Item("filtered prayer book", "It's the prayer book with the red glass pane laid over it.\nThe scribbles finally make sense! The lens reveals the phrase:\n'The beast waits in the shadow'\n\nUnder it, in handwriting is written:\n'For anyone trying to enter the hidden passage, the password is: PSWRD.'\n\nHuh, that kinda kills the mystery.", true))
      case "fractured nameplate" -> "broken nameplate" | "broken nameplate" -> "fractured nameplate" =>
        val nameplatePic = Source.fromResource("repairedNameplate.txt").mkString
        Some(Item("nameplate", "It's the nameplate of the bride. It now reads Adelaide Ermengard Mortis - A.E.M.\n\n" + nameplatePic, true))
      case "candle" -> "lantern" | "lantern" -> "candle" =>
        Some(Item("working lantern", "It's the lantern with a candle in it. I could light it if I had matches.", true))
      case "working lantern" -> "matches" | "matches" -> "working lantern" =>
        Some(Item("lit lantern", "It's the lantern with a lit candle inside.", true))
      case _ => None

  def getCode =
    this match
      case item: Lock => Some(item.code)
      case _ => None


end Item

class Lock(override val name: String, override val description: String, val code: String, val openMessage: String) extends Item(name, description, false)
