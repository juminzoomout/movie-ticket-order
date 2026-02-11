import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;

import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.awt.GridLayout;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import java.awt.event.ActionListener;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.awt.event.ActionEvent;

public class TicketChecker extends JDialog {

	private static final long serialVersionUID = 1L;
	private final JPanel contentPanel = new JPanel();
	private JTextField nameTextField;
	private JTextField phoneNumberTextField;
	private final Object lock = new Object(); // to synchronize
	private ArrayList<String> error; // to store what error the user occurred by storing the error message


	/**
	 * Create the dialog.
	 */
	public TicketChecker(JFrame parentFrame) {
		super(parentFrame, true);
		setBounds(100, 100, 450, 300);
		getContentPane().setLayout(new BorderLayout());
		contentPanel.setBorder(new EmptyBorder(5, 5, 5, 5));
		getContentPane().add(contentPanel, BorderLayout.CENTER);
		contentPanel.setLayout(new GridLayout(3, 0, 0, 0));
		{
			JLabel questionLabel = new JLabel("please fill your name and phone number in");
			questionLabel.setHorizontalAlignment(SwingConstants.CENTER);
			contentPanel.add(questionLabel);
		}
		{
			JPanel namePanel = new JPanel();
			contentPanel.add(namePanel);
			{
				JLabel nameLabel = new JLabel("Name :");
				namePanel.add(nameLabel);
			}
			{
				nameTextField = new JTextField();
				namePanel.add(nameTextField);
				nameTextField.setColumns(10);
			}
		}
		{
			JPanel phoneNumberPanel = new JPanel();
			contentPanel.add(phoneNumberPanel);
			{
				JLabel phoneNumberLabel = new JLabel("Phone Number :");
				phoneNumberPanel.add(phoneNumberLabel);
			}
			{
				phoneNumberTextField = new JTextField();
				phoneNumberPanel.add(phoneNumberTextField);
				phoneNumberTextField.setColumns(10);
			}
		}
		{
			JPanel buttonPane = new JPanel();
			buttonPane.setLayout(new FlowLayout(FlowLayout.RIGHT));
			getContentPane().add(buttonPane, BorderLayout.SOUTH);
			{
				JButton okButton = new JButton("OK");
				error = new ArrayList<>();
				okButton.addActionListener(new ActionListener() {
					public void actionPerformed(ActionEvent e) {
						try {
							// if the name field is empty, throw exception
							if(nameTextField.getText() == null || nameTextField.getText().isEmpty()) {
								throw new NameEmptyException();
							}
							// if there is a letter which is not an alphabet, throw exception
							if(!nameTextField.getText().replace(" ", "").matches("[A-Za-z]+")) {
								throw new NameNotAlphabetException();
							}
							// if the name starts with space, throw exception
							if(nameTextField.getText().charAt(0) == ' ') {
								throw new NameStartSpaceException();
							}
							// if the name ends with space, throw exception
							if(nameTextField.getText().charAt(nameTextField.getText().length() - 1) == ' ') {
								throw new NameEndSpaceException();
							}
							// if the name is not divided into first name and last name by space, throw exception
							if(nameTextField.getText().chars().filter(c -> c == ' ').count() != 1) {
								throw new NameFormatException();
							}
						}
						// add the error message for the exception to the error arraylist
						catch(NameEmptyException exception){
							error.add("Name field is empty.");
						}
						// add the error message for the exception to the error arraylist and make the input red to show that it's wrong
						catch(NameNotAlphabetException exception) {
							error.add("Name must be alphabetic.");
							nameTextField.setForeground(Color.RED);
						}
						// add the error message for the exception to the error arraylist and make the input red to show that it's wrong
						catch(NameStartSpaceException exception) {
							error.add("Name must not start with space.");
							nameTextField.setForeground(Color.RED);
						}
						// add the error message for the exception to the error arraylist and make the input red to show that it's wrong
						catch(NameEndSpaceException exception) {
							error.add("Name must not end with space.");
							nameTextField.setForeground(Color.RED);
						}
						// add the error message for the exception to the error arraylist and make the input red to show that it's wrong
						catch(NameFormatException exception) {
							error.add("Name format must be like 'Jumin Kim'.");
							nameTextField.setForeground(Color.RED);
						}
						// exception handling for phone number field
						try {
							// if the phone number field is empty, throw exception
							if(phoneNumberTextField.getText() == null || phoneNumberTextField.getText().isEmpty()) {
								throw new phoneEmptyException();
							}
							// if the input except '+' is not numeric, throw exception
							if(!phoneNumberTextField.getText().substring(1).chars().allMatch(Character::isDigit)) {
								throw new phoneNotNumberException();
							}
							// if the length of phone number is not 13, or the phone number doesn't start with '+8210', throw exception
							if(phoneNumberTextField.getText().length() != 13 || !phoneNumberTextField.getText().substring(0, 5).matches("\\+8210")) {
								throw new phoneFormatException();
							}
						}
						// add the error message for the exception to the error arraylist
						catch(phoneEmptyException exception) {
							error.add("Phone number field is empty.");
						}
						// add the error message for the exception to the error arraylist and make the input red to show that it's wrong
						catch(phoneNotNumberException exception) {
							error.add("Phone number must be numeric.");
							phoneNumberTextField.setForeground(Color.RED);
						}
						// add the error message for the exception to the error arraylist and make the input red to show that it's wrong
						catch(phoneFormatException exception) {
							error.add("Phone number must be 8 numbers, following '+8210'.");
							phoneNumberTextField.setForeground(Color.RED);
						}
						if (error.isEmpty()) {
				            synchronized (lock) {
				                ObjectMapper objectMapper = new ObjectMapper();
				                File jsonFile = new File("bookingInfo.json");
				                List<Map<String, Object>> bookingsList = new ArrayList<>();

				                try {
				                    if (jsonFile.exists()) {
				                        bookingsList = objectMapper.readValue(jsonFile, new TypeReference<List<Map<String, Object>>>() {});
				                    }

				                    // to filter
				                    String userName = nameTextField.getText();
				                    String userPhone = phoneNumberTextField.getText();

				                    List<Map<String, Object>> matchingBookings = new ArrayList<>();
				                    for (Map<String, Object> booking : bookingsList) {
				                        if (booking.get("name").equals(userName) && booking.get("phone").equals(userPhone)) {
				                            matchingBookings.add(booking);
				                        }
				                    }

				                    if (matchingBookings.isEmpty()) {
				                        JOptionPane.showMessageDialog(null, "No booking found for the provided name and phone number.", "No Booking Found", JOptionPane.INFORMATION_MESSAGE);
				                        dispose();
				                    } else {
				                        StringBuilder resultMessage = new StringBuilder("Your Booking Details:\n");
				                        for (Map<String, Object> booking : matchingBookings) {
				                            String seat = (String) booking.get("seat");
				                            Map<String, Object> screen = (Map<String, Object>) booking.get("screen");
				                            Map<String, Object> movie = (Map<String, Object>) screen.get("movie");
				                            String movieName = (String) movie.get("name");
				                            String time = (String) screen.get("time");

				                            resultMessage.append("- Movie: ").append(movieName)
				                                         .append("\n  Time: ").append(time)
				                                         .append("\n  Seat: ").append(seat)
				                                         .append("\n\n");
				                        }
				                        JOptionPane.showMessageDialog(null, resultMessage.toString(), "Booking Details", JOptionPane.INFORMATION_MESSAGE);
				                        dispose();
				                    }

				                } catch (IOException ex) {
				                    ex.printStackTrace();
				                    JOptionPane.showMessageDialog(null, "Failed to load booking data.", "Error", JOptionPane.ERROR_MESSAGE);
				                    dispose();
				                }
				            }
						}
						/*
						 * if there exists error for the user input, show the dialog with the message that what is wrong with your input,
						 * and if the user click ok, the red inputs turn back into black.
						 */
						else {
							String errorMessage = String.join("\n", error);
							JOptionPane.showMessageDialog(null, errorMessage, "Failure", JOptionPane.ERROR_MESSAGE);
							error.clear();
							nameTextField.setForeground(Color.BLACK);
							phoneNumberTextField.setForeground(Color.BLACK);
						}
					}
				});
				okButton.setActionCommand("OK");
				buttonPane.add(okButton);
				getRootPane().setDefaultButton(okButton);
			}
			{
				JButton cancelButton = new JButton("Cancel");
				cancelButton.addActionListener(new ActionListener() {
					public void actionPerformed(ActionEvent e) {
						dispose();
					}
				});
				cancelButton.setActionCommand("Cancel");
				buttonPane.add(cancelButton);
			}
		}
		
		setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
		setVisible(true);
	}

}
