
public class Screen {
	private Movie movie; // to store the object of the movie on screen
	private String time; // to store the time when the movie starts
	private int seats[][]; // to store the seat status of the screen
	
	public Screen(Movie movie, String time) {
		this.movie = movie;
		this.time = time;
		this.seats = new int[4][10];
	}
	
	// this function will make the seat reserved by getting row and column of the seat
	void refreshSeats(int row, int column) {
		this.seats[row][column] = 1;
	}

	public Movie getMovie() {
		return this.movie;
	}

	public void setMovie(Movie movie) {
		this.movie = movie;
	}

	public String getTime() {
		return this.time;
	}

	public void setTime(String time) {
		this.time = time;
	}

	public int[][] getSeats() {
		return this.seats;
	}

	public void setSeats(int[][] seats) {
		this.seats = seats;
	}
}
