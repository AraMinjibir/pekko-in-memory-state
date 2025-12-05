package booking


import org.apache.pekko.actor.typed.ActorRef

/** Commands accepted by the BookingStateActor.
 *
 * Each command carries an ActorRef[BookingState] for a response.
 * This makes it easy for clients/tests to assert the current actor state.
 */
sealed trait Command

final case class CreateBooking(ref: String, replyTo: ActorRef[BookingState]) extends Command
final case class MakePayment(replyTo: ActorRef[BookingState]) extends Command
final case class AssignTechnician(name: String, replyTo: ActorRef[BookingState]) extends Command
final case class GetState(replyTo: ActorRef[BookingState]) extends Command

