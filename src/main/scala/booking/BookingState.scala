package booking

/** Immutable state for a single booking actor. */
final case class BookingState(
                               bookingReference: String = "",
                               paymentStatus: Boolean = false,
                               technicianStatus: String = ""
                             ) {
  def exists: Boolean = bookingReference.nonEmpty
  def paid: Boolean = paymentStatus
}

