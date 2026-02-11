
public class MiddleSeatBooking extends Booking {

	public MiddleSeatBooking(String clientName, String clientPhoneNumber) {
		super(clientName, clientPhoneNumber);
	}
	
	// the function calculates the cost of seat of normal price to cost field
	@Override
	public void calculateCost() {
		super.setCost(10000);
	}
}
