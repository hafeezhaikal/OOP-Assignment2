import java.awt.*;
import java.util.ArrayList;
import javax.swing.*;

// Simple GUI for Assignment 3, using the classes from Assignment 2
public class TicketingGUI extends JFrame {

    private Event event = new Event("F1 Grand Prix", "10/10/2026", "Sepang Circuit", 20);
    private BookingManager manager = new BookingManager(event);
    private ArrayList<Ticket> tickets = new ArrayList<>();   // tickets shown on screen

    private JTextField txtName = new JTextField();
    private JTextField txtEmail = new JTextField();
    private JTextField txtPhone = new JTextField();
    private JTextField txtSeat = new JTextField();
    private JComboBox<String> cmbType = new JComboBox<>(new String[]{"Standard", "VIP", "EarlyBird"});
    private JCheckBox chkMeal = new JCheckBox("Meal package (VIP only)");
    private JTextArea txtOutput = new JTextArea(12, 45);

    public TicketingGUI() {
        setTitle("Ticketing System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        // input form
        JPanel form = new JPanel(new GridLayout(6, 2));
        form.add(new JLabel("Name:"));
        form.add(txtName);
        form.add(new JLabel("Email:"));
        form.add(txtEmail);
        form.add(new JLabel("Phone:"));
        form.add(txtPhone);
        form.add(new JLabel("Seat (1-20):"));
        form.add(txtSeat);
        form.add(new JLabel("Ticket type:"));
        form.add(cmbType);
        form.add(new JLabel(""));
        form.add(chkMeal);

        // buttons
        JButton btnBook = new JButton("Book");
        JButton btnView = new JButton("View");
        JButton btnCancel = new JButton("Cancel Seat");
        JButton btnTotal = new JButton("Total");

        JPanel buttons = new JPanel();
        buttons.add(btnBook);
        buttons.add(btnView);
        buttons.add(btnCancel);
        buttons.add(btnTotal);

        JPanel top = new JPanel(new BorderLayout());
        top.add(form, BorderLayout.CENTER);
        top.add(buttons, BorderLayout.SOUTH);

        txtOutput.setEditable(false);
        add(top, BorderLayout.NORTH);
        add(new JScrollPane(txtOutput), BorderLayout.CENTER);

        // event handling
        btnBook.addActionListener(e -> bookTicket());
        btnView.addActionListener(e -> viewTickets());
        btnCancel.addActionListener(e -> cancelTicket());
        btnTotal.addActionListener(e -> showTotal());

        pack();
    }

    private void bookTicket() {
        try {
            Customer customer = new Customer(txtName.getText(), txtEmail.getText(), txtPhone.getText());
            int seat = Integer.parseInt(txtSeat.getText());

            // Polymorphism: a Ticket reference holds a subclass object
            Ticket ticket;
            if (cmbType.getSelectedItem().equals("VIP")) {
                VIPTicket vip = new VIPTicket(event.getName(), event.getDate(), seat, 200, 300, true);
                if (chkMeal.isSelected()) {
                    vip.upgradeMeal();
                }
                ticket = vip;
            } else if (cmbType.getSelectedItem().equals("EarlyBird")) {
                ticket = new EarlyBirdTicket(event.getName(), event.getDate(), seat, 200, 20);
            } else {
                ticket = new StandardTicket(event.getName(), event.getDate(), seat, 200, "A");
            }

            if (manager.addBooking(ticket, customer)) {
                tickets.add(ticket);
                // the correct calculatePrice() is chosen at run time
                txtOutput.append("Booked " + ticket.getTicketType() + " seat " + seat
                        + ", price RM" + ticket.calculatePrice() + "\n");
                txtOutput.append("Benefits: " + ticket.getBenefits() + "\n");
            } else {
                txtOutput.append("Seat " + seat + " is not available.\n");
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Seat must be a number.");
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }

    private void viewTickets() {
        txtOutput.append("--- Booked tickets: " + tickets.size() + " ---\n");
        for (Ticket t : tickets) {
            txtOutput.append(t.toString() + "\n");
        }
    }

    // cancels the ticket for the seat number typed in the Seat box
    private void cancelTicket() {
        for (Ticket t : tickets) {
            if (txtSeat.getText().equals(String.valueOf(t.getSeatNumber()))) {
                manager.cancelBooking(t.getTicketID());
                tickets.remove(t);
                txtOutput.append("Booking cancelled for seat " + txtSeat.getText() + "\n");
                return;
            }
        }
        txtOutput.append("No booking found for that seat.\n");
    }

    private void showTotal() {
        txtOutput.append("Total: RM" + manager.calculateGrandTotal() + "\n");
    }

    public static void main(String[] args) {
        new TicketingGUI().setVisible(true);
    }
}
