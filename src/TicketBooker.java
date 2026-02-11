import java.awt.BorderLayout;
import java.awt.FlowLayout;

import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;
import java.awt.GridLayout;
import javax.swing.JLabel;
import javax.swing.JOptionPane;

import java.awt.GridBagLayout;
import java.awt.GridBagConstraints;
import java.awt.Insets;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import javax.swing.border.BevelBorder;
import javax.swing.border.LineBorder;
import java.awt.Color;
import javax.swing.JTextField;
import javax.swing.SwingWorker;
import java.awt.event.ActionListener;
import java.awt.event.ActionEvent;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.util.HashMap;
import javax.swing.SwingConstants;

public class TicketBooker extends JDialog {

	private static final long serialVersionUID = 1L;
	private final JPanel headerPanel = new JPanel();
	private JTextField nameTextField;
	private JTextField phoneNumberTextField;
	private JLabel totalCostLabel;
	private List<int[]> clickedSeats = new ArrayList<>();
	private Screen screen; // to store the screen which is chosen
	private final Object lock = new Object(); // to synchronize
	private static final String BOOKING_FILE = "bookingInfo.json"; // to store booking information to json file
	private ArrayList<String> error; // to store what error the user occurred by storing the error message
	private JLabel timerLabel;
	private TimerWorker timerWorker;

	// the function makes the user can select or cancel the seat and shows the estimated cost for the selection
	private void updateSeatSelection(JButton button, int row, int col) {
	    int[] seat = {row, col};

	    synchronized (lock) {
	        if (clickedSeats.stream().anyMatch(s -> s[0] == row && s[1] == col)) {
	            clickedSeats.removeIf(s -> s[0] == row && s[1] == col);
	            button.setBackground(null);
	        } else {
	            clickedSeats.add(seat);
	            button.setOpaque(true);
	            button.setBackground(Color.GRAY);
	        }
	    }
	    
	    double totalEstimatedCost = 0;

	    synchronized (lock) {
	        for (int[] clickedSeat : clickedSeats) {
	        	if(clickedSeat[0] == 0) {
	        		totalEstimatedCost += 8000;
	        	}
	        	else if(clickedSeat[0] == 1) {
	        		totalEstimatedCost += 10000;
	        	}
	        	else if(clickedSeat[0] == 2) {
	        		totalEstimatedCost += 9000;
	        	}
	        	else {
	        		totalEstimatedCost += 12000;
	        	}
	        }
	    }

	    totalCostLabel.setText(totalEstimatedCost + "₩");
	}
	
	// the function checks the time, shows to user, and notices the time out by multi-thread
	private void startTimer() {
        timerWorker = new TimerWorker();
        timerWorker.execute();
    }

    private class TimerWorker extends SwingWorker<Void, String> {
        private int minutes = 3;
        private int seconds = 0;

        @Override
        protected Void doInBackground() throws Exception {
            while (minutes > 0 || seconds > 0) {
                if (isCancelled()) {
                    return null;
                }
                Thread.sleep(1000);
                if (seconds == 0) {
                    minutes--;
                    seconds = 59;
                } else {
                    seconds--;
                }

                String timeRemaining = String.format("Time remaining: %d:%02d", minutes, seconds);
                publish(timeRemaining);
            }
            return null;
        }

        @Override
        protected void process(List<String> chunks) {
            timerLabel.setText(chunks.get(chunks.size() - 1));
        }

        @Override
        protected void done() {
        	if (!isCancelled()) {
                JOptionPane.showMessageDialog(null, "Time is over. Closing the dialog.", "Time Over", JOptionPane.WARNING_MESSAGE);
                dispose();
            }
        }
    }
    
    @Override
    public void dispose() {
        if (timerWorker != null && !timerWorker.isDone()) {
            timerWorker.cancel(true);
        }
        super.dispose();
    }
    
	/**
	 * Create the dialog.
	 */
	public TicketBooker(JFrame parentFrame, Screen screen) {
		super(parentFrame, true);
		this.screen = screen;
		setBounds(100, 100, 852, 630);
		getContentPane().setLayout(new BorderLayout());
		headerPanel.setBorder(new EmptyBorder(5, 5, 5, 5));
		getContentPane().add(headerPanel, BorderLayout.NORTH);
		headerPanel.setLayout(new BorderLayout(0, 0));
		{
			JLabel headerLabel = new JLabel("Buying The Tickets");
			headerLabel.setHorizontalAlignment(SwingConstants.CENTER);
			headerPanel.add(headerLabel, BorderLayout.CENTER);
			
			timerLabel = new JLabel("Time remaining: 3:00");
			timerLabel.setHorizontalAlignment(SwingConstants.RIGHT);
            headerPanel.add(timerLabel, BorderLayout.EAST);
		}
		{
			JPanel bodyPanel = new JPanel();
			getContentPane().add(bodyPanel, BorderLayout.CENTER);
			bodyPanel.setLayout(new GridLayout(0, 1, 0, 0));
			{
				JPanel seatsPanel = new JPanel();
				seatsPanel.setBorder(new LineBorder(new Color(0, 0, 0)));
				bodyPanel.add(seatsPanel);
				GridBagLayout gbl_seatsPanel = new GridBagLayout();
				gbl_seatsPanel.columnWidths = new int[] {0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0};
				gbl_seatsPanel.rowHeights = new int[]{0, 0, 0, 0, 0, 0, 0, 0};
				gbl_seatsPanel.columnWeights = new double[]{0.0, 0.0, 0.0, 0.0, 0.0, 1.0, 0.0, 0.0, 0.0, 0.0, 0.0, Double.MIN_VALUE};
				gbl_seatsPanel.rowWeights = new double[]{1.0, 0.0, 1.0, 0.0, 0.0, 0.0, 0.0, Double.MIN_VALUE};
				
				// to show the visualization of seats(select, cancel, reserved, etc)
				seatsPanel.setLayout(gbl_seatsPanel);
				{
					JPanel panel_2 = new JPanel();
					GridBagConstraints gbc_panel_2 = new GridBagConstraints();
					gbc_panel_2.insets = new Insets(0, 0, 5, 5);
					gbc_panel_2.fill = GridBagConstraints.BOTH;
					gbc_panel_2.gridx = 5;
					gbc_panel_2.gridy = 0;
					seatsPanel.add(panel_2, gbc_panel_2);
				}
				{
					JLabel screenLabel = new JLabel("Screen");
					GridBagConstraints gbc_screenLabel = new GridBagConstraints();
					gbc_screenLabel.insets = new Insets(0, 0, 5, 5);
					gbc_screenLabel.gridx = 5;
					gbc_screenLabel.gridy = 1;
					seatsPanel.add(screenLabel, gbc_screenLabel);
				}
				{
					JPanel panel_2 = new JPanel();
					GridBagConstraints gbc_panel_2 = new GridBagConstraints();
					gbc_panel_2.insets = new Insets(0, 0, 5, 5);
					gbc_panel_2.fill = GridBagConstraints.BOTH;
					gbc_panel_2.gridx = 5;
					gbc_panel_2.gridy = 2;
					seatsPanel.add(panel_2, gbc_panel_2);
				}
				{
					JButton a1Button = new JButton("A1");
				    if (screen.getSeats()[0][0] == 1) {
				        a1Button.setEnabled(false);
				        a1Button.setOpaque(true);
				        a1Button.setBackground(Color.BLACK);
				    }
					a1Button.addActionListener(new ActionListener() {
						public void actionPerformed(ActionEvent e) {
							updateSeatSelection(a1Button, 0, 0);
						}
					});
					GridBagConstraints gbc_a1Button = new GridBagConstraints();
					gbc_a1Button.insets = new Insets(0, 0, 5, 5);
					gbc_a1Button.gridx = 0;
					gbc_a1Button.gridy = 3;
					seatsPanel.add(a1Button, gbc_a1Button);
				}
				{
					JButton a2Button = new JButton("A2");
				    if (screen.getSeats()[0][1] == 1) {
				        a2Button.setEnabled(false);
				        a2Button.setOpaque(true);
				        a2Button.setBackground(Color.BLACK);
				    }
					a2Button.addActionListener(new ActionListener() {
						public void actionPerformed(ActionEvent e) {
							updateSeatSelection(a2Button, 0, 1);
						}
					});
					GridBagConstraints gbc_a2Button = new GridBagConstraints();
					gbc_a2Button.insets = new Insets(0, 0, 5, 5);
					gbc_a2Button.gridx = 1;
					gbc_a2Button.gridy = 3;
					seatsPanel.add(a2Button, gbc_a2Button);
				}
				{
					JButton a3Button = new JButton("A3");
				    if (screen.getSeats()[0][2] == 1) {
				        a3Button.setEnabled(false);
				        a3Button.setOpaque(true);
				        a3Button.setBackground(Color.BLACK);
				    }
					a3Button.addActionListener(new ActionListener() {
						public void actionPerformed(ActionEvent e) {
							updateSeatSelection(a3Button, 0, 2);
						}
					});
					GridBagConstraints gbc_a3Button = new GridBagConstraints();
					gbc_a3Button.insets = new Insets(0, 0, 5, 5);
					gbc_a3Button.gridx = 2;
					gbc_a3Button.gridy = 3;
					seatsPanel.add(a3Button, gbc_a3Button);
				}
				{
					JButton a4Button = new JButton("A4");
				    if (screen.getSeats()[0][3] == 1) {
				        a4Button.setEnabled(false);
				        a4Button.setOpaque(true);
				        a4Button.setBackground(Color.BLACK);
				    }
					a4Button.addActionListener(new ActionListener() {
						public void actionPerformed(ActionEvent e) {
							updateSeatSelection(a4Button, 0, 3);
						}
					});
					GridBagConstraints gbc_a4Button = new GridBagConstraints();
					gbc_a4Button.insets = new Insets(0, 0, 5, 5);
					gbc_a4Button.gridx = 3;
					gbc_a4Button.gridy = 3;
					seatsPanel.add(a4Button, gbc_a4Button);
				}
				{
					JButton a5Button = new JButton("A5");
				    if (screen.getSeats()[0][4] == 1) {
				        a5Button.setEnabled(false);
				        a5Button.setOpaque(true);
				        a5Button.setBackground(Color.BLACK);
				    }
					a5Button.addActionListener(new ActionListener() {
						public void actionPerformed(ActionEvent e) {
							updateSeatSelection(a5Button, 0, 4);
						}
					});
					GridBagConstraints gbc_a5Button = new GridBagConstraints();
					gbc_a5Button.insets = new Insets(0, 0, 5, 5);
					gbc_a5Button.gridx = 4;
					gbc_a5Button.gridy = 3;
					seatsPanel.add(a5Button, gbc_a5Button);
				}
				{
					JButton a6Button = new JButton("A6");
				    if (screen.getSeats()[0][5] == 1) {
				        a6Button.setEnabled(false);
				        a6Button.setOpaque(true);
				        a6Button.setBackground(Color.BLACK);
				    }
					a6Button.addActionListener(new ActionListener() {
						public void actionPerformed(ActionEvent e) {
							updateSeatSelection(a6Button, 0, 5);
						}
					});
					GridBagConstraints gbc_a6Button = new GridBagConstraints();
					gbc_a6Button.insets = new Insets(0, 0, 5, 5);
					gbc_a6Button.gridx = 6;
					gbc_a6Button.gridy = 3;
					seatsPanel.add(a6Button, gbc_a6Button);
				}
				{
					JButton a7Button = new JButton("A7");
				    if (screen.getSeats()[0][6] == 1) {
				        a7Button.setEnabled(false);
				        a7Button.setOpaque(true);
				        a7Button.setBackground(Color.BLACK);
				    }
					a7Button.addActionListener(new ActionListener() {
						public void actionPerformed(ActionEvent e) {
							updateSeatSelection(a7Button, 0, 6);
						}
					});
					GridBagConstraints gbc_a7Button = new GridBagConstraints();
					gbc_a7Button.insets = new Insets(0, 0, 5, 5);
					gbc_a7Button.gridx = 7;
					gbc_a7Button.gridy = 3;
					seatsPanel.add(a7Button, gbc_a7Button);
				}
				{
					JButton a8Button = new JButton("A8");
				    if (screen.getSeats()[0][7] == 1) {
				        a8Button.setEnabled(false);
				        a8Button.setOpaque(true);
				        a8Button.setBackground(Color.BLACK);
				    }
					a8Button.addActionListener(new ActionListener() {
						public void actionPerformed(ActionEvent e) {
							updateSeatSelection(a8Button, 0, 7);
						}
					});
					GridBagConstraints gbc_a8Button = new GridBagConstraints();
					gbc_a8Button.insets = new Insets(0, 0, 5, 5);
					gbc_a8Button.gridx = 8;
					gbc_a8Button.gridy = 3;
					seatsPanel.add(a8Button, gbc_a8Button);
				}
				{
					JButton a9Button = new JButton("A9");
				    if (screen.getSeats()[0][8] == 1) {
				        a9Button.setEnabled(false);
				        a9Button.setOpaque(true);
				        a9Button.setBackground(Color.BLACK);
				    }
					a9Button.addActionListener(new ActionListener() {
						public void actionPerformed(ActionEvent e) {
							updateSeatSelection(a9Button, 0, 8);
						}
					});
					GridBagConstraints gbc_a9Button = new GridBagConstraints();
					gbc_a9Button.insets = new Insets(0, 0, 5, 5);
					gbc_a9Button.gridx = 9;
					gbc_a9Button.gridy = 3;
					seatsPanel.add(a9Button, gbc_a9Button);
				}
				{
					JButton a10Button = new JButton("A10");
				    if (screen.getSeats()[0][9] == 1) {
				        a10Button.setEnabled(false);
				        a10Button.setOpaque(true);
				        a10Button.setBackground(Color.BLACK);
				    }
					a10Button.addActionListener(new ActionListener() {
						public void actionPerformed(ActionEvent e) {
							updateSeatSelection(a10Button, 0, 9);
						}
					});
					GridBagConstraints gbc_a10Button = new GridBagConstraints();
					gbc_a10Button.insets = new Insets(0, 0, 5, 0);
					gbc_a10Button.gridx = 10;
					gbc_a10Button.gridy = 3;
					seatsPanel.add(a10Button, gbc_a10Button);
				}
				{
					JButton b1Button = new JButton("B1");
				    if (screen.getSeats()[1][0] == 1) {
				        b1Button.setEnabled(false);
				        b1Button.setOpaque(true);
				        b1Button.setBackground(Color.BLACK);
				    }
					b1Button.addActionListener(new ActionListener() {
						public void actionPerformed(ActionEvent e) {
							updateSeatSelection(b1Button, 1, 0);
						}
					});
					GridBagConstraints gbc_b1Button = new GridBagConstraints();
					gbc_b1Button.insets = new Insets(0, 0, 5, 5);
					gbc_b1Button.gridx = 0;
					gbc_b1Button.gridy = 4;
					seatsPanel.add(b1Button, gbc_b1Button);
				}
				{
					JButton b2Button = new JButton("B2");
				    if (screen.getSeats()[1][1] == 1) {
				        b2Button.setEnabled(false);
				        b2Button.setOpaque(true);
				        b2Button.setBackground(Color.BLACK);
				    }
					b2Button.addActionListener(new ActionListener() {
						public void actionPerformed(ActionEvent e) {
							updateSeatSelection(b2Button, 1, 1);
						}
					});
					GridBagConstraints gbc_b2Button = new GridBagConstraints();
					gbc_b2Button.insets = new Insets(0, 0, 5, 5);
					gbc_b2Button.gridx = 1;
					gbc_b2Button.gridy = 4;
					seatsPanel.add(b2Button, gbc_b2Button);
				}
				{
					JButton b3Button = new JButton("B3");
				    if (screen.getSeats()[1][2] == 1) {
				        b3Button.setEnabled(false);
				        b3Button.setOpaque(true);
				        b3Button.setBackground(Color.BLACK);
				    }
					b3Button.addActionListener(new ActionListener() {
						public void actionPerformed(ActionEvent e) {
							updateSeatSelection(b3Button, 1, 2);
						}
					});
					GridBagConstraints gbc_b3Button = new GridBagConstraints();
					gbc_b3Button.insets = new Insets(0, 0, 5, 5);
					gbc_b3Button.gridx = 2;
					gbc_b3Button.gridy = 4;
					seatsPanel.add(b3Button, gbc_b3Button);
				}
				{
					JButton b4Button = new JButton("B4");
				    if (screen.getSeats()[1][3] == 1) {
				        b4Button.setEnabled(false);
				        b4Button.setOpaque(true);
				        b4Button.setBackground(Color.BLACK);
				    }
					b4Button.addActionListener(new ActionListener() {
						public void actionPerformed(ActionEvent e) {
							updateSeatSelection(b4Button, 1, 3);
						}
					});
					GridBagConstraints gbc_b4Button = new GridBagConstraints();
					gbc_b4Button.insets = new Insets(0, 0, 5, 5);
					gbc_b4Button.gridx = 3;
					gbc_b4Button.gridy = 4;
					seatsPanel.add(b4Button, gbc_b4Button);
				}
				{
					JButton b5Button = new JButton("B5");
				    if (screen.getSeats()[1][4] == 1) {
				        b5Button.setEnabled(false);
				        b5Button.setOpaque(true);
				        b5Button.setBackground(Color.BLACK);
				    }
					b5Button.addActionListener(new ActionListener() {
						public void actionPerformed(ActionEvent e) {
							updateSeatSelection(b5Button, 1, 4);
						}
					});
					GridBagConstraints gbc_b5Button = new GridBagConstraints();
					gbc_b5Button.insets = new Insets(0, 0, 5, 5);
					gbc_b5Button.gridx = 4;
					gbc_b5Button.gridy = 4;
					seatsPanel.add(b5Button, gbc_b5Button);
				}
				{
					JButton b6Button = new JButton("B6");
				    if (screen.getSeats()[1][5] == 1) {
				        b6Button.setEnabled(false);
				        b6Button.setOpaque(true);
				        b6Button.setBackground(Color.BLACK);
				    }
					b6Button.addActionListener(new ActionListener() {
						public void actionPerformed(ActionEvent e) {
							updateSeatSelection(b6Button, 1, 5);
						}
					});
					GridBagConstraints gbc_b6Button = new GridBagConstraints();
					gbc_b6Button.insets = new Insets(0, 0, 5, 5);
					gbc_b6Button.gridx = 6;
					gbc_b6Button.gridy = 4;
					seatsPanel.add(b6Button, gbc_b6Button);
				}
				{
					JButton b7Button = new JButton("B7");
				    if (screen.getSeats()[1][6] == 1) {
				        b7Button.setEnabled(false);
				        b7Button.setOpaque(true);
				        b7Button.setBackground(Color.BLACK);
				    }
					b7Button.addActionListener(new ActionListener() {
						public void actionPerformed(ActionEvent e) {
							updateSeatSelection(b7Button, 1, 6);
						}
					});
					GridBagConstraints gbc_b7Button = new GridBagConstraints();
					gbc_b7Button.insets = new Insets(0, 0, 5, 5);
					gbc_b7Button.gridx = 7;
					gbc_b7Button.gridy = 4;
					seatsPanel.add(b7Button, gbc_b7Button);
				}
				{
					JButton b8Button = new JButton("B8");
				    if (screen.getSeats()[1][7] == 1) {
				        b8Button.setEnabled(false);
				        b8Button.setOpaque(true);
				        b8Button.setBackground(Color.BLACK);
				    }
					b8Button.addActionListener(new ActionListener() {
						public void actionPerformed(ActionEvent e) {
							updateSeatSelection(b8Button, 1, 7);
						}
					});
					GridBagConstraints gbc_b8Button = new GridBagConstraints();
					gbc_b8Button.insets = new Insets(0, 0, 5, 5);
					gbc_b8Button.gridx = 8;
					gbc_b8Button.gridy = 4;
					seatsPanel.add(b8Button, gbc_b8Button);
				}
				{
					JButton b9Button = new JButton("B9");
				    if (screen.getSeats()[1][8] == 1) {
				        b9Button.setEnabled(false);
				        b9Button.setOpaque(true);
				        b9Button.setBackground(Color.BLACK);
				    }
					b9Button.addActionListener(new ActionListener() {
						public void actionPerformed(ActionEvent e) {
							updateSeatSelection(b9Button, 1, 8);
						}
					});
					GridBagConstraints gbc_b9Button = new GridBagConstraints();
					gbc_b9Button.insets = new Insets(0, 0, 5, 5);
					gbc_b9Button.gridx = 9;
					gbc_b9Button.gridy = 4;
					seatsPanel.add(b9Button, gbc_b9Button);
				}
				{
					JButton b10Button = new JButton("B10");
				    if (screen.getSeats()[1][9] == 1) {
				        b10Button.setEnabled(false);
				        b10Button.setOpaque(true);
				        b10Button.setBackground(Color.BLACK);
				    }
					b10Button.addActionListener(new ActionListener() {
						public void actionPerformed(ActionEvent e) {
							updateSeatSelection(b10Button, 1, 9);
						}
					});
					GridBagConstraints gbc_b10Button = new GridBagConstraints();
					gbc_b10Button.insets = new Insets(0, 0, 5, 0);
					gbc_b10Button.gridx = 10;
					gbc_b10Button.gridy = 4;
					seatsPanel.add(b10Button, gbc_b10Button);
				}
				{
					JButton c1Button = new JButton("C1");
				    if (screen.getSeats()[2][0] == 1) {
				        c1Button.setEnabled(false);
				        c1Button.setOpaque(true);
				        c1Button.setBackground(Color.BLACK);
				    }
					c1Button.addActionListener(new ActionListener() {
						public void actionPerformed(ActionEvent e) {
							updateSeatSelection(c1Button, 2, 0);
						}
					});
					GridBagConstraints gbc_c1Button = new GridBagConstraints();
					gbc_c1Button.insets = new Insets(0, 0, 5, 5);
					gbc_c1Button.gridx = 0;
					gbc_c1Button.gridy = 5;
					seatsPanel.add(c1Button, gbc_c1Button);
				}
				{
					JButton c2Button = new JButton("C2");
				    if (screen.getSeats()[2][1] == 1) {
				        c2Button.setEnabled(false);
				        c2Button.setOpaque(true);
				        c2Button.setBackground(Color.BLACK);
				    }
					c2Button.addActionListener(new ActionListener() {
						public void actionPerformed(ActionEvent e) {
							updateSeatSelection(c2Button, 2, 1);
						}
					});
					GridBagConstraints gbc_c2Button = new GridBagConstraints();
					gbc_c2Button.insets = new Insets(0, 0, 5, 5);
					gbc_c2Button.gridx = 1;
					gbc_c2Button.gridy = 5;
					seatsPanel.add(c2Button, gbc_c2Button);
				}
				{
					JButton c3Button = new JButton("C3");
				    if (screen.getSeats()[2][2] == 1) {
				        c3Button.setEnabled(false);
				        c3Button.setOpaque(true);
				        c3Button.setBackground(Color.BLACK);
				    }
					c3Button.addActionListener(new ActionListener() {
						public void actionPerformed(ActionEvent e) {
							updateSeatSelection(c3Button, 2, 2);
						}
					});
					GridBagConstraints gbc_c3Button = new GridBagConstraints();
					gbc_c3Button.insets = new Insets(0, 0, 5, 5);
					gbc_c3Button.gridx = 2;
					gbc_c3Button.gridy = 5;
					seatsPanel.add(c3Button, gbc_c3Button);
				}
				{
					JButton c4Button = new JButton("C4");
				    if (screen.getSeats()[2][3] == 1) {
				        c4Button.setEnabled(false);
				        c4Button.setOpaque(true);
				        c4Button.setBackground(Color.BLACK);
				    }
					c4Button.addActionListener(new ActionListener() {
						public void actionPerformed(ActionEvent e) {
							updateSeatSelection(c4Button, 2, 3);
						}
					});
					GridBagConstraints gbc_c4Button = new GridBagConstraints();
					gbc_c4Button.insets = new Insets(0, 0, 5, 5);
					gbc_c4Button.gridx = 3;
					gbc_c4Button.gridy = 5;
					seatsPanel.add(c4Button, gbc_c4Button);
				}
				{
					JButton c5Button = new JButton("C5");
				    if (screen.getSeats()[2][4] == 1) {
				        c5Button.setEnabled(false);
				        c5Button.setOpaque(true);
				        c5Button.setBackground(Color.BLACK);
				    }
					c5Button.addActionListener(new ActionListener() {
						public void actionPerformed(ActionEvent e) {
							updateSeatSelection(c5Button, 2, 4);
						}
					});
					GridBagConstraints gbc_c5Button = new GridBagConstraints();
					gbc_c5Button.insets = new Insets(0, 0, 5, 5);
					gbc_c5Button.gridx = 4;
					gbc_c5Button.gridy = 5;
					seatsPanel.add(c5Button, gbc_c5Button);
				}
				{
					JButton c6Button = new JButton("C6");
				    if (screen.getSeats()[2][5] == 1) {
				        c6Button.setEnabled(false);
				        c6Button.setOpaque(true);
				        c6Button.setBackground(Color.BLACK);
				    }
					c6Button.addActionListener(new ActionListener() {
						public void actionPerformed(ActionEvent e) {
							updateSeatSelection(c6Button, 2, 5);
						}
					});
					GridBagConstraints gbc_c6Button = new GridBagConstraints();
					gbc_c6Button.insets = new Insets(0, 0, 5, 5);
					gbc_c6Button.gridx = 6;
					gbc_c6Button.gridy = 5;
					seatsPanel.add(c6Button, gbc_c6Button);
				}
				{
					JButton c7Button = new JButton("C7");
				    if (screen.getSeats()[2][6] == 1) {
				        c7Button.setEnabled(false);
				        c7Button.setOpaque(true);
				        c7Button.setBackground(Color.BLACK);
				    }
					c7Button.addActionListener(new ActionListener() {
						public void actionPerformed(ActionEvent e) {
							updateSeatSelection(c7Button, 2, 6);
						}
					});
					GridBagConstraints gbc_c7Button = new GridBagConstraints();
					gbc_c7Button.insets = new Insets(0, 0, 5, 5);
					gbc_c7Button.gridx = 7;
					gbc_c7Button.gridy = 5;
					seatsPanel.add(c7Button, gbc_c7Button);
				}
				{
					JButton c8Button = new JButton("C8");
				    if (screen.getSeats()[2][7] == 1) {
				        c8Button.setEnabled(false);
				        c8Button.setOpaque(true);
				        c8Button.setBackground(Color.BLACK);
				    }
					c8Button.addActionListener(new ActionListener() {
						public void actionPerformed(ActionEvent e) {
							updateSeatSelection(c8Button, 2, 7);
						}
					});
					GridBagConstraints gbc_c8Button = new GridBagConstraints();
					gbc_c8Button.insets = new Insets(0, 0, 5, 5);
					gbc_c8Button.gridx = 8;
					gbc_c8Button.gridy = 5;
					seatsPanel.add(c8Button, gbc_c8Button);
				}
				{
					JButton c9Button = new JButton("C9");
				    if (screen.getSeats()[2][8] == 1) {
				        c9Button.setEnabled(false);
				        c9Button.setOpaque(true);
				        c9Button.setBackground(Color.BLACK);
				    }
					c9Button.addActionListener(new ActionListener() {
						public void actionPerformed(ActionEvent e) {
							updateSeatSelection(c9Button, 2, 8);
						}
					});
					GridBagConstraints gbc_c9Button = new GridBagConstraints();
					gbc_c9Button.insets = new Insets(0, 0, 5, 5);
					gbc_c9Button.gridx = 9;
					gbc_c9Button.gridy = 5;
					seatsPanel.add(c9Button, gbc_c9Button);
				}
				{
					JButton c10Button = new JButton("C10");
				    if (screen.getSeats()[2][9] == 1) {
				        c10Button.setEnabled(false);
				        c10Button.setOpaque(true);
				        c10Button.setBackground(Color.BLACK);
				    }
					c10Button.addActionListener(new ActionListener() {
						public void actionPerformed(ActionEvent e) {
							updateSeatSelection(c10Button, 2, 9);
						}
					});
					GridBagConstraints gbc_c10Button = new GridBagConstraints();
					gbc_c10Button.insets = new Insets(0, 0, 5, 0);
					gbc_c10Button.gridx = 10;
					gbc_c10Button.gridy = 5;
					seatsPanel.add(c10Button, gbc_c10Button);
				}
				{
					JButton d1Button = new JButton("D1");
				    if (screen.getSeats()[3][0] == 1) {
				        d1Button.setEnabled(false);
				        d1Button.setOpaque(true);
				        d1Button.setBackground(Color.BLACK);
				    }
					d1Button.addActionListener(new ActionListener() {
						public void actionPerformed(ActionEvent e) {
							updateSeatSelection(d1Button, 3, 0);
						}
					});
					GridBagConstraints gbc_d1Button = new GridBagConstraints();
					gbc_d1Button.insets = new Insets(0, 0, 0, 5);
					gbc_d1Button.gridx = 0;
					gbc_d1Button.gridy = 6;
					seatsPanel.add(d1Button, gbc_d1Button);
				}
				{
					JButton d2Button = new JButton("D2");
				    if (screen.getSeats()[3][1] == 1) {
				        d2Button.setEnabled(false);
				        d2Button.setOpaque(true);
				        d2Button.setBackground(Color.BLACK);
				    }
					d2Button.addActionListener(new ActionListener() {
						public void actionPerformed(ActionEvent e) {
							updateSeatSelection(d2Button, 3, 1);
						}
					});
					GridBagConstraints gbc_d2Button = new GridBagConstraints();
					gbc_d2Button.insets = new Insets(0, 0, 0, 5);
					gbc_d2Button.gridx = 1;
					gbc_d2Button.gridy = 6;
					seatsPanel.add(d2Button, gbc_d2Button);
				}
				{
					JButton d3Button = new JButton("D3");
				    if (screen.getSeats()[3][2] == 1) {
				        d3Button.setEnabled(false);
				        d3Button.setOpaque(true);
				        d3Button.setBackground(Color.BLACK);
				    }
					d3Button.addActionListener(new ActionListener() {
						public void actionPerformed(ActionEvent e) {
							updateSeatSelection(d3Button, 3, 2);
						}
					});
					GridBagConstraints gbc_d3Button = new GridBagConstraints();
					gbc_d3Button.insets = new Insets(0, 0, 0, 5);
					gbc_d3Button.gridx = 2;
					gbc_d3Button.gridy = 6;
					seatsPanel.add(d3Button, gbc_d3Button);
				}
				{
					JButton d4Button = new JButton("D4");
				    if (screen.getSeats()[3][3] == 1) {
				        d4Button.setEnabled(false);
				        d4Button.setOpaque(true);
				        d4Button.setBackground(Color.BLACK);
				    }
					d4Button.addActionListener(new ActionListener() {
						public void actionPerformed(ActionEvent e) {
							updateSeatSelection(d4Button, 3, 3);
						}
					});
					GridBagConstraints gbc_d4Button = new GridBagConstraints();
					gbc_d4Button.insets = new Insets(0, 0, 0, 5);
					gbc_d4Button.gridx = 3;
					gbc_d4Button.gridy = 6;
					seatsPanel.add(d4Button, gbc_d4Button);
				}
				{
					JButton d5Button = new JButton("D5");
				    if (screen.getSeats()[3][4] == 1) {
				        d5Button.setEnabled(false);
				        d5Button.setOpaque(true);
				        d5Button.setBackground(Color.BLACK);
				    }
					d5Button.addActionListener(new ActionListener() {
						public void actionPerformed(ActionEvent e) {
							updateSeatSelection(d5Button, 3, 4);
						}
					});
					GridBagConstraints gbc_d5Button = new GridBagConstraints();
					gbc_d5Button.insets = new Insets(0, 0, 0, 5);
					gbc_d5Button.gridx = 4;
					gbc_d5Button.gridy = 6;
					seatsPanel.add(d5Button, gbc_d5Button);
				}
				{
					JButton d6Button = new JButton("D6");
				    if (screen.getSeats()[3][5] == 1) {
				        d6Button.setEnabled(false);
				        d6Button.setOpaque(true);
				        d6Button.setBackground(Color.BLACK);
				    }
					d6Button.addActionListener(new ActionListener() {
						public void actionPerformed(ActionEvent e) {
							updateSeatSelection(d6Button, 3, 5);
						}
					});
					GridBagConstraints gbc_d6Button = new GridBagConstraints();
					gbc_d6Button.insets = new Insets(0, 0, 0, 5);
					gbc_d6Button.gridx = 6;
					gbc_d6Button.gridy = 6;
					seatsPanel.add(d6Button, gbc_d6Button);
				}
				{
					JButton d7Button = new JButton("D7");
				    if (screen.getSeats()[3][6] == 1) {
				        d7Button.setEnabled(false);
				        d7Button.setOpaque(true);
				        d7Button.setBackground(Color.BLACK);
				    }
					d7Button.addActionListener(new ActionListener() {
						public void actionPerformed(ActionEvent e) {
							updateSeatSelection(d7Button, 3, 6);
						}
					});
					GridBagConstraints gbc_d7Button = new GridBagConstraints();
					gbc_d7Button.insets = new Insets(0, 0, 0, 5);
					gbc_d7Button.gridx = 7;
					gbc_d7Button.gridy = 6;
					seatsPanel.add(d7Button, gbc_d7Button);
				}
				{
					JButton d8Button = new JButton("D8");
				    if (screen.getSeats()[3][7] == 1) {
				        d8Button.setEnabled(false);
				        d8Button.setOpaque(true);
				        d8Button.setBackground(Color.BLACK);
				    }
					d8Button.addActionListener(new ActionListener() {
						public void actionPerformed(ActionEvent e) {
							updateSeatSelection(d8Button, 3, 7);
						}
					});
					GridBagConstraints gbc_d8Button = new GridBagConstraints();
					gbc_d8Button.insets = new Insets(0, 0, 0, 5);
					gbc_d8Button.gridx = 8;
					gbc_d8Button.gridy = 6;
					seatsPanel.add(d8Button, gbc_d8Button);
				}
				{
					JButton d9Button = new JButton("D9");
				    if (screen.getSeats()[3][8] == 1) {
				        d9Button.setEnabled(false);
				        d9Button.setOpaque(true);
				        d9Button.setBackground(Color.BLACK);
				    }
					d9Button.addActionListener(new ActionListener() {
						public void actionPerformed(ActionEvent e) {
							updateSeatSelection(d9Button, 3, 8);
						}
					});
					GridBagConstraints gbc_d9Button = new GridBagConstraints();
					gbc_d9Button.insets = new Insets(0, 0, 0, 5);
					gbc_d9Button.gridx = 9;
					gbc_d9Button.gridy = 6;
					seatsPanel.add(d9Button, gbc_d9Button);
				}
				{
					JButton d10Button = new JButton("D10");
				    if (screen.getSeats()[3][9] == 1) {
				        d10Button.setEnabled(false);
				        d10Button.setOpaque(true);
				        d10Button.setBackground(Color.BLACK);
				    }
					d10Button.addActionListener(new ActionListener() {
						public void actionPerformed(ActionEvent e) {
							updateSeatSelection(d10Button, 3, 9);
						}
					});
					GridBagConstraints gbc_d10Button = new GridBagConstraints();
					gbc_d10Button.gridx = 10;
					gbc_d10Button.gridy = 6;
					seatsPanel.add(d10Button, gbc_d10Button);
				}
			}
			{
				JPanel clientPanel = new JPanel();
				bodyPanel.add(clientPanel);
				GridBagLayout gbl_clientPanel = new GridBagLayout();
				gbl_clientPanel.columnWidths = new int[]{0, 0, 0, 0, 0, 0};
				gbl_clientPanel.rowHeights = new int[]{0, 0, 0, 0, 0, 0};
				gbl_clientPanel.columnWeights = new double[]{1.0, 0.0, 0.0, 1.0, 1.0, Double.MIN_VALUE};
				gbl_clientPanel.rowWeights = new double[]{1.0, 0.0, 0.0, 1.0, 1.0, Double.MIN_VALUE};
				
				// to store the user input(client name, client phone number)
				clientPanel.setLayout(gbl_clientPanel);
				{
					JPanel panel_2 = new JPanel();
					GridBagConstraints gbc_panel_2 = new GridBagConstraints();
					gbc_panel_2.insets = new Insets(0, 0, 5, 5);
					gbc_panel_2.fill = GridBagConstraints.BOTH;
					gbc_panel_2.gridx = 0;
					gbc_panel_2.gridy = 0;
					clientPanel.add(panel_2, gbc_panel_2);
				}
				{
					JLabel nameLabel = new JLabel("Name :");
					GridBagConstraints gbc_nameLabel = new GridBagConstraints();
					gbc_nameLabel.insets = new Insets(0, 0, 5, 5);
					gbc_nameLabel.gridx = 1;
					gbc_nameLabel.gridy = 1;
					clientPanel.add(nameLabel, gbc_nameLabel);
				}
				{
					nameTextField = new JTextField();
					GridBagConstraints gbc_nameTextField = new GridBagConstraints();
					gbc_nameTextField.insets = new Insets(0, 0, 5, 5);
					gbc_nameTextField.fill = GridBagConstraints.HORIZONTAL;
					gbc_nameTextField.gridx = 3;
					gbc_nameTextField.gridy = 1;
					clientPanel.add(nameTextField, gbc_nameTextField);
					nameTextField.setColumns(10);
				}
				{
					JLabel phoneNumberLabel = new JLabel("Phone Number :");
					GridBagConstraints gbc_phoneNumberLabel = new GridBagConstraints();
					gbc_phoneNumberLabel.insets = new Insets(0, 0, 5, 5);
					gbc_phoneNumberLabel.gridx = 1;
					gbc_phoneNumberLabel.gridy = 3;
					clientPanel.add(phoneNumberLabel, gbc_phoneNumberLabel);
				}
				{
					phoneNumberTextField = new JTextField();
					GridBagConstraints gbc_phoneNumberTextField = new GridBagConstraints();
					gbc_phoneNumberTextField.insets = new Insets(0, 0, 5, 5);
					gbc_phoneNumberTextField.fill = GridBagConstraints.HORIZONTAL;
					gbc_phoneNumberTextField.gridx = 3;
					gbc_phoneNumberTextField.gridy = 3;
					clientPanel.add(phoneNumberTextField, gbc_phoneNumberTextField);
					phoneNumberTextField.setColumns(10);
				}
				{
					JLabel costLabel = new JLabel("Cost :");
					GridBagConstraints gbc_costLabel = new GridBagConstraints();
					gbc_costLabel.insets = new Insets(0, 0, 0, 5);
					gbc_costLabel.gridx = 1;
					gbc_costLabel.gridy = 4;
					clientPanel.add(costLabel, gbc_costLabel);
				}
				{
					totalCostLabel = new JLabel("");
					GridBagConstraints gbc_totalCostLabel = new GridBagConstraints();
					gbc_totalCostLabel.insets = new Insets(0, 0, 0, 5);
					gbc_totalCostLabel.gridx = 3;
					gbc_totalCostLabel.gridy = 4;
					clientPanel.add(totalCostLabel, gbc_totalCostLabel);
				}
				{
					JPanel panel_2 = new JPanel();
					GridBagConstraints gbc_panel_2 = new GridBagConstraints();
					gbc_panel_2.fill = GridBagConstraints.BOTH;
					gbc_panel_2.gridx = 4;
					gbc_panel_2.gridy = 4;
					clientPanel.add(panel_2, gbc_panel_2);
				}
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
						try {
							if(clickedSeats.isEmpty()) {
								throw new clickedSeatEmptyException();
							}
						}
						catch(clickedSeatEmptyException exception) {
							error.add("No seat is chosen.");
						}
						// if there is no error for the user input, show the dialog with the message that submission is successfully done, and clear all the input fields
						if(error.isEmpty()) {
							synchronized (lock) {
								ObjectMapper objectMapper = new ObjectMapper();
						        File jsonFile = new File(BOOKING_FILE);
						        List<Map<String, Object>> bookingsList = new ArrayList<>();
						        String seat;
						        
						        try {
						        	if (jsonFile.exists()) {
						        		bookingsList = objectMapper.readValue(jsonFile, new TypeReference<List<Map<String, Object>>>() {});
						        	}
						        	
						        	// to make booking object with polymorphism
						        	for (int[] clickedSeat : clickedSeats) {
						        		Booking booking;
						        		if(clickedSeat[0] == 0) {
						        			booking = new FrontSeatBooking(nameTextField.getText(), phoneNumberTextField.getText());
						        			String seatRow = "A";
						        			String seatColumn = String.valueOf(clickedSeat[1] + 1);
						        			seat = seatRow + seatColumn;
						        		}
						        		else if(clickedSeat[0] == 1) {
						        			booking = new MiddleSeatBooking(nameTextField.getText(), phoneNumberTextField.getText());
						        			String seatRow = "B";
						        			String seatColumn = String.valueOf(clickedSeat[1] + 1);
						        			seat = seatRow + seatColumn;
						        		}
						        		else if(clickedSeat[0] == 2) {
						        			booking = new BackSeatBooking(nameTextField.getText(), phoneNumberTextField.getText());
						        			String seatRow = "C";
						        			String seatColumn = String.valueOf(clickedSeat[1] + 1);
						        			seat = seatRow + seatColumn;
						        		}
						        		else {
						        			booking = new PremiumSeatBooking(nameTextField.getText(), phoneNumberTextField.getText());
						        			String seatRow = "D";
						        			String seatColumn = String.valueOf(clickedSeat[1] + 1);
						        			seat = seatRow + seatColumn;
						        		}
						        		
						        		int[][] changeSeats = screen.getSeats();
						        		changeSeats[clickedSeat[0]][clickedSeat[1]] = 1;
						        		screen.setSeats(changeSeats);
						            
						        		if(booking != null) {
						        			booking.calculateCost();
						        			booking.setBookedScreen(screen);
						        			booking.setBookedSeat(seat);

						        			Map<String, Object> bookingData = new HashMap<>();
						        			bookingData.put("name", booking.getClientName());
						        			bookingData.put("phone", booking.getClientPhoneNumber());
						        			bookingData.put("cost", booking.getCost());
						        			bookingData.put("screen", booking.getBookedScreen());
						        			bookingData.put("seat", booking.getBookedSeat());


						        			bookingsList.add(bookingData);
						        		}
						        	}

						        	objectMapper.writerWithDefaultPrettyPrinter().writeValue(jsonFile, bookingsList);
						        }
						        catch (IOException exception) {
						            exception.printStackTrace();
						            JOptionPane.showMessageDialog(null, "Failed to save booking data.", "Error", JOptionPane.ERROR_MESSAGE);
						        }
							}
							JOptionPane.showMessageDialog(null, "Successfully booked", "Success", JOptionPane.INFORMATION_MESSAGE);
							dispose();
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
		
		startTimer();
		
		setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
		setVisible(true);
	}
	


}
