import java.util.ArrayList;

public class Movie {
	private String name; // to store the name of the movie
	private ArrayList<String> genre; // to store the genres of the movie
	private String runningtime; // to store the running time of the movie
	private String description; // to store the short description of the movie
	
	public Movie(String name, ArrayList<String> genre, String runningtime, String description) {
		this.name = name;
		this.genre = genre;
		this.runningtime = runningtime;
		this.description = description;
	}

	public String getName() {
		return this.name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public ArrayList<String> getGenre() {
		return this.genre;
	}

	public void setGenre(ArrayList<String> genre) {
		this.genre = genre;
	}

	public String getRunningtime() {
		return this.runningtime;
	}

	public void setRunningtime(String runningtime) {
		this.runningtime = runningtime;
	}

	public String getDescription() {
		return this.description;
	}

	public void setDescription(String description) {
		this.description = description;
	}
	
	
}
