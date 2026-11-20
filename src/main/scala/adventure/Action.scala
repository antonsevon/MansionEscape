package main.scala.adventure

import scala.io.Source

/* The class `Action` represents actions that a player may take in a text adventure game.
  `Action` objects are constructed on the basis of textual commands and are, in effect,
   parsers for such commands. An action object is immutable after creation.*/
class Action(input: String):

  private val commandText = input.trim.toLowerCase
  private val verb        = commandText.takeWhile( _ != ' ' )
  private val modifiers   = commandText.drop(verb.length).trim

  val welcomeMessage = Source.fromResource("welcomeMessage.txt").mkString

  /* Causes the given player to take the action represented by this object, assuming
     that the command was understood. Returns a description of what happened as a result
     of the action (such as “You go west.”). The description is returned in an `Option`
     wrapper; if the command was not recognized, `None` is returned. */
  def execute(actor: Player): Option[String] =
    this.verb match
      case "enter"     => Some(actor.enter(this.modifiers))
      case "quit"      => Some(actor.quit())
      case "examine"   => Some(actor.examine(this.modifiers))
      case "get"       => Some(actor.get(this.modifiers))
      case "drop"      => Some(actor.drop(this.modifiers))
      case "inventory" => Some(actor.inventory)
      case "use"       => Some(actor.use(this.modifiers))
      case "open"      => Some(actor.open(this.modifiers))
      case "help"      => Some(actor.help)
      case "start"     => Some(welcomeMessage)
      case other       => None

  // Returns a textual description of the action object, for debugging purposes.
  override def toString = s"$verb (modifiers: $modifiers)"

end Action

