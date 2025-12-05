package booking


import org.apache.pekko.actor.typed.scaladsl.Behaviors
import org.apache.pekko.actor.typed.{ActorRef, Behavior}


object BookingActor {

  /** Public factory for the Booking actor. */
  def apply(): Behavior[Command] =
    Behaviors.setup { ctx =>
      ctx.log.info("BookingStateActor started (initial empty state).")
      behavior(BookingState())
    }

  /** Stateful behavior that returns a new behavior with updated state. */
  private def behavior(state: BookingState): Behavior[Command] =
    Behaviors.receive { (ctx, msg) =>
      msg match {

        // CreateBooking: only when no booking exists yet.
        case CreateBooking(ref, replyTo) =>
          if (state.exists) {
            ctx.log.warn(s"CreateBooking rejected — booking already exists: ${state.bookingReference}")
            replyTo ! state
            Behaviors.same
          } else {
            val updated = state.copy(bookingReference = ref)
            ctx.log.info(s"Booking created: $ref")
            replyTo ! updated
            behavior(updated)
          }

        // MakePayment: booking must exist; cannot pay twice.
        case MakePayment(replyTo) =>
          if (!state.exists) {
            ctx.log.warn("MakePayment rejected — booking does not exist.")
            replyTo ! state
            Behaviors.same
          } else if (state.paid) {
            ctx.log.warn("MakePayment rejected — payment already made.")
            replyTo ! state
            Behaviors.same
          } else {
            val updated = state.copy(paymentStatus = true)
            ctx.log.info(s"Payment recorded for booking=${state.bookingReference}")
            replyTo ! updated
            behavior(updated)
          }

        // AssignTechnician: booking must exist AND payment must have been made.
        case AssignTechnician(name, replyTo) =>
          if (!state.exists) {
            ctx.log.warn("AssignTechnician rejected — booking does not exist.")
            replyTo ! state
            Behaviors.same
          } else if (!state.paid) {
            ctx.log.warn("AssignTechnician rejected — payment not completed.")
            replyTo ! state
            Behaviors.same
          } else {
            val updated = state.copy(technicianStatus = name)
            ctx.log.info(s"Technician '$name' assigned to booking=${state.bookingReference}")
            replyTo ! updated
            behavior(updated)
          }

        // GetState: reply with current state
        case GetState(replyTo) =>
          replyTo ! state
          Behaviors.same
      }
    }
}

