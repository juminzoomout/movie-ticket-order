import java.awt.EventQueue;

import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;

import java.awt.GridBagLayout;
import java.awt.BorderLayout;
import javax.swing.JLabel;
import javax.swing.JButton;
import java.awt.GridLayout;
import java.awt.Image;
import java.io.File;
import java.net.URL;
import java.util.ArrayList;

import javax.swing.SwingConstants;
import java.awt.Color;
import javax.swing.JTextArea;
import javax.swing.border.CompoundBorder;
import javax.swing.border.LineBorder;

import com.sun.tools.javac.Main;
import java.awt.event.ActionListener;
import java.awt.event.ActionEvent;

public class Home extends JFrame {

	private static final long serialVersionUID = 1L;
	private JPanel contentPanel;
	private JPanel headerPanel;
	private JPanel bodyPanel;
	private JLabel appLabel;
	private JButton checkingBookingButton;
	private JLabel nowShowingLabel;
	private JPanel moviesPanel;
	private JPanel movie1Panel;
	private JPanel movie2Panel;
	private JPanel movie3Panel;
	private JTextArea movie1Info;
	private JLabel movie1Image;
	private JLabel movie2Image;
	private JTextArea movie2Info;
	private JLabel movie3Image;
	private JTextArea movie3Info;
	private JPanel movie1TimeTable;
	private JLabel movie1time1Label;
	private JButton movie1time1Button;
	private JLabel movie1time2Label;
	private JButton movie1time2Button;
	private JLabel movie1time3Label;
	private JLabel movie1time4Label;
	private JButton movie1time3Button;
	private JButton movie1time4Button;
	private JLabel movie1time5Label;
	private JButton movie1time5Button;
	private JPanel movie2TimeTable;
	private JLabel movie2time1Label;
	private JButton movie2time1Button;
	private JLabel movie2time2Label;
	private JButton movie2time2Button;
	private JLabel movie2time3Label;
	private JButton movie2time3Button;
	private JLabel movie2time4Label;
	private JButton movie2time4Button;
	private JLabel movie2time5Label;
	private JButton movie2time5Button;
	private JPanel movie3TimeTable;
	private JLabel movie3time1Label;
	private JButton movie3time1Button;
	private JLabel movie3time2Label;
	private JButton movie3time2Button;
	private JLabel movie3time3Label;
	private JButton movie3time3Button;
	private JLabel movie3time4Label;
	private JButton movie3time4Button;
	private JLabel movie3time5Label;
	private JButton movie3time5Button;
	private JFrame frame = Home.this;
	
	private Movie movie1;
	private Movie movie2;
	private Movie movie3;

	/**
	 * Launch the application.
	 */
	public static void main(String[] args) {
		EventQueue.invokeLater(new Runnable() {
			public void run() {
				try {
					Home frame = new Home();
					frame.setVisible(true);
				} catch (Exception e) {
					e.printStackTrace();
				}
			}
		});
	}

	/**
	 * Create the frame.
	 */
	public Home() {
		setTitle("JuminCinema");
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setBounds(100, 100, 1016, 895);
		contentPanel = new JPanel();
		contentPanel.setBorder(new EmptyBorder(5, 5, 5, 5));

		setContentPane(contentPanel);
		contentPanel.setLayout(new BorderLayout(0, 0));
		
		headerPanel = new JPanel();
		contentPanel.add(headerPanel, BorderLayout.NORTH);
		headerPanel.setLayout(new GridLayout(1, 2));
		
		appLabel = new JLabel("Jumin Cinema", JLabel.CENTER);
		headerPanel.add(appLabel);
		
		// to call the ticket checker dialog
		checkingBookingButton = new JButton("Check The Booking");
		checkingBookingButton.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				TicketChecker ticketChecker = new TicketChecker(frame);
			}
		});
		headerPanel.add(checkingBookingButton);
		
		bodyPanel = new JPanel();
		contentPanel.add(bodyPanel, BorderLayout.CENTER);
		bodyPanel.setLayout(new BorderLayout(0, 0));
		
		nowShowingLabel = new JLabel("Now Showing");
		nowShowingLabel.setBackground(Color.WHITE);
		nowShowingLabel.setHorizontalAlignment(SwingConstants.CENTER);
		bodyPanel.add(nowShowingLabel, BorderLayout.NORTH);
		
		moviesPanel = new JPanel();
		bodyPanel.add(moviesPanel, BorderLayout.CENTER);
		moviesPanel.setLayout(new GridLayout(0, 1, 0, 0));
		
		// to store movie1 - The Shawshank Redemption
		ArrayList<String> movie1Genre = new ArrayList<String>();
		movie1Genre.add("Epic");
		movie1Genre.add("Period Drama");
		movie1Genre.add("Prison Drama");
		movie1Genre.add("Drama");
		movie1 = new Movie("The Shawshank Redemption", movie1Genre, "2h 22m", "A banker convicted of uxoricide forms a friendship over a quarter century with a hardened \nconvict, "
				+ "while maintaining his innocence and trying to remain hopeful through simple \ncompassion.");
		
		movie1Panel = new JPanel();
		movie1Panel.setBorder(new LineBorder(new Color(0, 0, 0), 1, true));
		moviesPanel.add(movie1Panel);
		movie1Panel.setLayout(new BorderLayout(0, 0));
		
		ClassLoader classLoader = Main.class.getClassLoader();
		URL resource1 = classLoader.getResource("assets/movie1.png"); // "/" 없이 사용
	    ImageIcon originalIcon1 = new ImageIcon(resource1);
	    Image scaledImage1 = originalIcon1.getImage().getScaledInstance(180, 270, Image.SCALE_SMOOTH);
	    ImageIcon scaledIcon1 = new ImageIcon(scaledImage1);

		movie1Image = new JLabel("");
		movie1Panel.add(movie1Image, BorderLayout.WEST);
		movie1Image.setIcon(scaledIcon1);
		
		movie1Info = new JTextArea();
		movie1Panel.add(movie1Info, BorderLayout.CENTER);
		movie1Info.append("\nName: " + movie1.getName());
		movie1Info.append("\n\nGenre: " + movie1.getGenre().toString());
		movie1Info.append("\n\nRunning time: " + movie1.getRunningtime());
		movie1Info.append("\n\nDescription:\n" + movie1.getDescription());
		
		// to make screen object by time
		Screen screen11 = new Screen(movie1, "08:00");
		Screen screen12 = new Screen(movie1, "11:00");
		Screen screen13 = new Screen(movie1, "14:00");
		Screen screen14 = new Screen(movie1, "17:00");
		Screen screen15 = new Screen(movie1, "20:00");
		
		// to call the ticket booker dialog
		movie1TimeTable = new JPanel();
		movie1Panel.add(movie1TimeTable, BorderLayout.EAST);
		movie1TimeTable.setLayout(new GridLayout(5, 2, 0, 0));
		
		movie1time1Label = new JLabel("08:00~");
		movie1time1Label.setHorizontalAlignment(SwingConstants.CENTER);
		movie1TimeTable.add(movie1time1Label);
		
		movie1time1Button = new JButton("Buy Tickets");
		movie1time1Button.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				TicketBooker ticketBooker = new TicketBooker(frame, screen11);
			}
		});
		movie1TimeTable.add(movie1time1Button);
		
		movie1time2Label = new JLabel("11:00~");
		movie1time2Label.setHorizontalAlignment(SwingConstants.CENTER);
		movie1TimeTable.add(movie1time2Label);
		
		movie1time2Button = new JButton("Buy Tickets");
		movie1time2Button.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				TicketBooker ticketBooker = new TicketBooker(frame, screen12);
			}
		});
		movie1TimeTable.add(movie1time2Button);
		
		movie1time3Label = new JLabel("14:00~");
		movie1time3Label.setHorizontalAlignment(SwingConstants.CENTER);
		movie1TimeTable.add(movie1time3Label);
		
		movie1time3Button = new JButton("Buy Tickets");
		movie1time3Button.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				TicketBooker ticketBooker = new TicketBooker(frame, screen13);
			}
		});
		movie1TimeTable.add(movie1time3Button);
		
		movie1time4Label = new JLabel("17:00~");
		movie1time4Label.setHorizontalAlignment(SwingConstants.CENTER);
		movie1TimeTable.add(movie1time4Label);
		
		movie1time4Button = new JButton("Buy Tickets");
		movie1time4Button.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				TicketBooker ticketBooker = new TicketBooker(frame, screen14);
			}
		});
		movie1TimeTable.add(movie1time4Button);
		
		movie1time5Label = new JLabel("20:00~");
		movie1time5Label.setHorizontalAlignment(SwingConstants.CENTER);
		movie1TimeTable.add(movie1time5Label);
		
		movie1time5Button = new JButton("Buy Tickets");
		movie1time5Button.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				TicketBooker ticketBooker = new TicketBooker(frame, screen15);
			}
		});
		movie1TimeTable.add(movie1time5Button);
		
		// to store movie2 - The Godfather
		ArrayList<String> movie2Genre = new ArrayList<String>();
		movie2Genre.add("Epic");
		movie2Genre.add("Gangster");
		movie2Genre.add("Tragedy");
		movie2Genre.add("Crime");
		movie2Genre.add("Drama");
		movie2 = new Movie("The Godfather", movie2Genre, "2h 55m", "The aging patriarch of an organized crime dynasty transfers control of his clandestine empire \nto his reluctant son.");
		
		movie2Panel = new JPanel();
		movie2Panel.setBorder(new LineBorder(new Color(0, 0, 0)));
		moviesPanel.add(movie2Panel);
		movie2Panel.setLayout(new BorderLayout(0, 0));
		
		URL resource2 = classLoader.getResource("assets/movie2.png"); // "/" 없이 사용
	    ImageIcon originalIcon2 = new ImageIcon(resource2);
	    Image scaledImage2 = originalIcon2.getImage().getScaledInstance(180, 270, Image.SCALE_SMOOTH);
	    ImageIcon scaledIcon2 = new ImageIcon(scaledImage2);
		
		movie2Image = new JLabel("");
		movie2Panel.add(movie2Image, BorderLayout.WEST);
		movie2Image.setIcon(scaledIcon2);
		
		movie2Info = new JTextArea();
		movie2Panel.add(movie2Info, BorderLayout.CENTER);
		movie2Info.append("\nName: " + movie2.getName());
		movie2Info.append("\n\nGenre: " + movie2.getGenre().toString());
		movie2Info.append("\n\nRunning time: " + movie2.getRunningtime());
		movie2Info.append("\n\nDescription:\n" + movie2.getDescription());
		
		// to make screen object by time
		Screen screen21 = new Screen(movie2, "08:30");
		Screen screen22 = new Screen(movie2, "11:30");
		Screen screen23 = new Screen(movie2, "14:30");
		Screen screen24 = new Screen(movie2, "17:30");
		Screen screen25 = new Screen(movie2, "20:30");
		
		// to call the ticket booker dialog
		movie2TimeTable = new JPanel();
		movie2Panel.add(movie2TimeTable, BorderLayout.EAST);
		movie2TimeTable.setLayout(new GridLayout(5, 2, 0, 0));
		
		movie2time1Label = new JLabel("08:30~");
		movie2time1Label.setHorizontalAlignment(SwingConstants.CENTER);
		movie2TimeTable.add(movie2time1Label);
		
		movie2time1Button = new JButton("Buy Tickets");
		movie2time1Button.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				TicketBooker ticketBooker = new TicketBooker(frame, screen21);
			}
		});
		movie2TimeTable.add(movie2time1Button);
		
		movie2time2Label = new JLabel("11:30~");
		movie2time2Label.setHorizontalAlignment(SwingConstants.CENTER);
		movie2TimeTable.add(movie2time2Label);
		
		movie2time2Button = new JButton("Buy Tickets");
		movie2time2Button.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				TicketBooker ticketBooker = new TicketBooker(frame, screen22);
			}
		});
		movie2TimeTable.add(movie2time2Button);
		
		movie2time3Label = new JLabel("14:30~");
		movie2time3Label.setHorizontalAlignment(SwingConstants.CENTER);
		movie2TimeTable.add(movie2time3Label);
		
		movie2time3Button = new JButton("Buy Tickets");
		movie2time3Button.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				TicketBooker ticketBooker = new TicketBooker(frame, screen23);
			}
		});
		movie2TimeTable.add(movie2time3Button);
		
		movie2time4Label = new JLabel("17:30~");
		movie2time4Label.setHorizontalAlignment(SwingConstants.CENTER);
		movie2TimeTable.add(movie2time4Label);
		
		movie2time4Button = new JButton("Buy Tickets");
		movie2time4Button.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				TicketBooker ticketBooker = new TicketBooker(frame, screen24);
			}
		});
		movie2TimeTable.add(movie2time4Button);
		
		movie2time5Label = new JLabel("20:30~");
		movie2time5Label.setHorizontalAlignment(SwingConstants.CENTER);
		movie2TimeTable.add(movie2time5Label);
		
		movie2time5Button = new JButton("Buy Tickets");
		movie2time5Button.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				TicketBooker ticketBooker = new TicketBooker(frame, screen25);
			}
		});
		movie2TimeTable.add(movie2time5Button);
		
		// to store movie3 - The Dark Knight
		ArrayList<String> movie3Genre = new ArrayList<String>();
		movie3Genre.add("Action Epic");
		movie3Genre.add("Epic");
		movie3Genre.add("Superhero");
		movie3Genre.add("Action");
		movie3Genre.add("Crime");
		movie3Genre.add("Drama");
		movie3Genre.add("Thriller");
		movie3 = new Movie("The Dark Knight", movie3Genre, "2h 32m", "When a menace known as the Joker wreaks havoc and chaos on the people of Gotham, \nBatman, James Gordon and Harvey "
				+ "Dent must work together to put an end to the madness.");
		
		// to call the ticket booker dialog
		movie3Panel = new JPanel();
		movie3Panel.setBorder(new LineBorder(new Color(0, 0, 0)));
		moviesPanel.add(movie3Panel);
		movie3Panel.setLayout(new BorderLayout(0, 0));
		
		URL resource3 = classLoader.getResource("assets/movie3.png"); // "/" 없이 사용
	    ImageIcon originalIcon3 = new ImageIcon(resource3);
	    Image scaledImage3 = originalIcon3.getImage().getScaledInstance(180, 270, Image.SCALE_SMOOTH);
	    ImageIcon scaledIcon3 = new ImageIcon(scaledImage3);
		
		movie3Image = new JLabel("");
		movie3Panel.add(movie3Image, BorderLayout.WEST);
		movie3Image.setIcon(scaledIcon3);
		
		movie3Info = new JTextArea();
		movie3Panel.add(movie3Info, BorderLayout.CENTER);
		movie3Info.append("\nName: " + movie3.getName());
		movie3Info.append("\n\nGenre: " + movie3.getGenre().toString());
		movie3Info.append("\n\nRunning time: " + movie3.getRunningtime());
		movie3Info.append("\n\nDescription:\n" + movie3.getDescription());
		
		// to make screen object by time
		Screen screen31 = new Screen(movie3, "09:00");
		Screen screen32 = new Screen(movie3, "12:00");
		Screen screen33 = new Screen(movie3, "15:00");
		Screen screen34 = new Screen(movie3, "18:00");
		Screen screen35 = new Screen(movie3, "21:00");
		
		movie3TimeTable = new JPanel();
		movie3Panel.add(movie3TimeTable, BorderLayout.EAST);
		movie3TimeTable.setLayout(new GridLayout(5, 2, 0, 0));
		
		movie3time1Label = new JLabel("09:00~");
		movie3time1Label.setHorizontalAlignment(SwingConstants.CENTER);
		movie3TimeTable.add(movie3time1Label);
		
		movie3time1Button = new JButton("Buy Tickets");
		movie3time1Button.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				TicketBooker ticketBooker = new TicketBooker(frame, screen31);
			}
		});
		movie3TimeTable.add(movie3time1Button);
		
		movie3time2Label = new JLabel("12:00~");
		movie3time2Label.setHorizontalAlignment(SwingConstants.CENTER);
		movie3TimeTable.add(movie3time2Label);
		
		movie3time2Button = new JButton("Buy Tickets");
		movie3time2Button.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				TicketBooker ticketBooker = new TicketBooker(frame, screen32);
			}
		});
		movie3TimeTable.add(movie3time2Button);
		
		movie3time3Label = new JLabel("15:00~");
		movie3time3Label.setHorizontalAlignment(SwingConstants.CENTER);
		movie3TimeTable.add(movie3time3Label);
		
		movie3time3Button = new JButton("Buy Tickets");
		movie3time3Button.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				TicketBooker ticketBooker = new TicketBooker(frame, screen33);
			}
		});
		movie3TimeTable.add(movie3time3Button);
		
		movie3time4Label = new JLabel("18:00~");
		movie3time4Label.setHorizontalAlignment(SwingConstants.CENTER);
		movie3TimeTable.add(movie3time4Label);
		
		movie3time4Button = new JButton("Buy Tickets");
		movie3time4Button.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				TicketBooker ticketBooker = new TicketBooker(frame, screen34);
			}
		});
		movie3TimeTable.add(movie3time4Button);
		
		movie3time5Label = new JLabel("21:00~");
		movie3time5Label.setHorizontalAlignment(SwingConstants.CENTER);
		movie3TimeTable.add(movie3time5Label);
		
		movie3time5Button = new JButton("Buy Tickets");
		movie3time5Button.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				TicketBooker ticketBooker = new TicketBooker(frame, screen35);
			}
		});
		movie3TimeTable.add(movie3time5Button);
	}

}
