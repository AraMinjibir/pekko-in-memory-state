import booking.{AssignTechnician, BookingActor, BookingState, Command, CreateBooking, GetState, MakePayment}
import org.apache.pekko.actor.typed.ActorSystem
import org.apache.pekko.util.Timeout
import org.apache.pekko.actor.typed.scaladsl.AskPattern._

import scala.concurrent.Await
import scala.concurrent.duration._
import scala.concurrent.ExecutionContext.Implicits.global

object Main {

  def main(args: Array[String]): Unit = {

    // 1️⃣ Create the actor system
    val system: ActorSystem[Command] = ActorSystem(BookingActor(), "BookingSystem")

    // 2️⃣ Implicits required by ask
    implicit val timeout: Timeout = Timeout(3.seconds)
    implicit val scheduler: org.apache.pekko.actor.typed.Scheduler = system.scheduler

    // 3️⃣ Step-by-step booking interactions
    val createdFuture = system.ask[BookingState](ref => CreateBooking("BK-1001", ref))
    val createdState = Await.result(createdFuture, 3.seconds)
    println(s"After create -> $createdState")

    val paymentFuture = system.ask[BookingState](ref => MakePayment(ref))
    val paymentState = Await.result(paymentFuture, 3.seconds)
    println(s"After payment -> $paymentState")

    val assignTechFuture = system.ask[BookingState](ref => AssignTechnician("Ara Minjibir", ref))
    val assignedState = Await.result(assignTechFuture, 3.seconds)
    println(s"After assign -> $assignedState")

    val getStateFuture = system.ask[BookingState](ref => GetState(ref))
    val finalState = Await.result(getStateFuture, 3.seconds)
    println(s"Final state -> $finalState")

    // 4️⃣ Terminate actor system
    system.terminate()
  }
}
