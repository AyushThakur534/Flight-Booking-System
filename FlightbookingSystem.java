import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class FlightbookingSystem {

    JFrame frame;
    static String selectedSeat = "";

    public static void main(String[] args) {
        new FlightbookingSystem().login();
    }

    Connection getConnection() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            return DriverManager.getConnection(
                    "jdbc:mysql://localhost:3306/flightdb",
                    "root",
                    "deep"
            );
        } catch(Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    void login() {
        frame = new JFrame("Login");
        frame.setSize(400,250);
        frame.setLayout(new GridLayout(4,2,10,10));
        frame.setLocationRelativeTo(null);

        JTextField user = new JTextField();
        JPasswordField pass = new JPasswordField();
        JButton loginBtn = new JButton("Login");

        frame.add(new JLabel("Username:"));
        frame.add(user);
        frame.add(new JLabel("Password:"));
        frame.add(pass);
        frame.add(new JLabel(""));
        frame.add(loginBtn);

        frame.setVisible(true);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        loginBtn.addActionListener(e -> {
            if(user.getText().equals("deep") &&
               new String(pass.getPassword()).equals("deep")) {
                frame.dispose();
                dashboard();
            } else {
                JOptionPane.showMessageDialog(frame,"Invalid Login");
            }
        });
    }

    void dashboard() {
        frame = new JFrame("Dashboard");
        frame.setSize(450,350);
        frame.setLocationRelativeTo(null);

        JPanel panel = new JPanel(new GridLayout(5,1,10,10));
        panel.setBackground(new Color(30,144,255));

        JLabel title = new JLabel("FLIGHT RESERVATION SYSTEM", JLabel.CENTER);
        title.setForeground(Color.WHITE);

        JButton book = new JButton("Book Ticket");
        JButton flights = new JButton("View Flights");
        JButton admin = new JButton("Admin Panel");
        JButton exit = new JButton("Exit");

        panel.add(title);
        panel.add(book);
        panel.add(flights);
        panel.add(admin);
        panel.add(exit);

        frame.add(panel);
        frame.setVisible(true);

        frame.addKeyListener(new KeyAdapter() {
            boolean dark = false;
            public void keyPressed(KeyEvent e) {
                if(e.getKeyCode() == KeyEvent.VK_SPACE) {
                    dark = !dark;
                    panel.setBackground(dark ? Color.DARK_GRAY : new Color(30,144,255));
                }
            }
        });

        frame.setFocusable(true);

        book.addActionListener(e -> bookingForm());
        flights.addActionListener(e -> showFlights());
        admin.addActionListener(e -> adminPanel());
        exit.addActionListener(e -> System.exit(0));
    }

    void showFlights() {
        String data[][] = {
                {"501","Buddha Air","Kathmandu-Pokhara","4500"},
                {"502","Buddha Air","Pokhara-Kathmandu","4500"},
                {"611","Yeti Airlines","Kathmandu-Biratnagar","7000"},
                {"701","Nepal Airlines","Kathmandu-Delhi","12000"}
        };

        String col[] = {"Flight","Airline","Route","Fare"};

        JTable table = new JTable(data,col);
        JFrame f = new JFrame("Flights");
        f.add(new JScrollPane(table));
        f.setSize(600,300);
        f.setLocationRelativeTo(null);
        f.setVisible(true);
    }

    void bookingForm() {
        JFrame f = new JFrame("Book Ticket");
        f.setSize(500,650);
        f.setLayout(new GridLayout(13,2,10,10));
        f.setLocationRelativeTo(null);

        JTextField name = new JTextField();
        JTextField passport = new JTextField();

        JComboBox<String> flight = new JComboBox<>(new String[]{"501","502","611","701"});
        JComboBox<String> trip = new JComboBox<>(new String[]{"One-way","Round-trip"});

        JTextField dep = new JTextField("DD/MM/YYYY");
        JTextField ret = new JTextField("DD/MM/YYYY");

        dep.setForeground(Color.GRAY);
        ret.setForeground(Color.GRAY);

        dep.addFocusListener(new FocusAdapter() {
            public void focusGained(FocusEvent e) {
                if(dep.getText().equals("DD/MM/YYYY")) {
                    dep.setText("");
                    dep.setForeground(Color.BLACK);
                }
            }
            public void focusLost(FocusEvent e) {
                if(dep.getText().isEmpty()) {
                    dep.setText("DD/MM/YYYY");
                    dep.setForeground(Color.GRAY);
                }
            }
        });

        ret.addFocusListener(new FocusAdapter() {
            public void focusGained(FocusEvent e) {
                if(ret.getText().equals("DD/MM/YYYY")) {
                    ret.setText("");
                    ret.setForeground(Color.BLACK);
                }
            }
            public void focusLost(FocusEvent e) {
                if(ret.getText().isEmpty()) {
                    ret.setText("DD/MM/YYYY");
                    ret.setForeground(Color.GRAY);
                }
            }
        });

        JTextField adult = new JTextField("0");
        JTextField child = new JTextField("0");
        JTextField infant = new JTextField("0");

        JLabel totalLabel = new JLabel("Total: Rs.0");

        JButton calc = new JButton("Calculate Fare");
        JButton confirm = new JButton("Confirm Booking");
        JButton seatBtn = new JButton("Select Seat");

        ret.setEnabled(false);

        trip.addActionListener(e -> {
            boolean isRound = trip.getSelectedItem().equals("Round-trip");
            ret.setEnabled(isRound);
            if(!isRound) {
                ret.setText("DD/MM/YYYY");
                ret.setForeground(Color.GRAY);
            }
        });

        seatBtn.addActionListener(e ->
                seatSelection(flight.getSelectedItem().toString())
        );

        f.add(new JLabel("Name:")); f.add(name);
        f.add(new JLabel("Passport:")); f.add(passport);
        f.add(new JLabel("Flight:")); f.add(flight);
        f.add(new JLabel("Trip:")); f.add(trip);
        f.add(new JLabel("Departure Date:")); f.add(dep);
        f.add(new JLabel("Return Date:")); f.add(ret);
        f.add(new JLabel("Adults:")); f.add(adult);
        f.add(new JLabel("Children:")); f.add(child);
        f.add(new JLabel("Infants:")); f.add(infant);
        f.add(seatBtn); f.add(new JLabel("Seat:"));

        f.add(calc); f.add(totalLabel);
        f.add(new JLabel("")); f.add(confirm);

        f.setVisible(true);

        calc.addActionListener(e -> {
            try {
                double total = fare(
                        Integer.parseInt(adult.getText()),
                        Integer.parseInt(child.getText()),
                        Integer.parseInt(infant.getText()),
                        Integer.parseInt((String)flight.getSelectedItem()),
                        trip.getSelectedItem().toString()
                );
                totalLabel.setText("Total: Rs." + total);
            } catch(Exception ex) {
                JOptionPane.showMessageDialog(f,"Invalid Input!");
            }
        });

        confirm.addActionListener(e -> {
            try {
                int a = Integer.parseInt(adult.getText());
                int c = Integer.parseInt(child.getText());
                int i = Integer.parseInt(infant.getText());

                double total = fare(a,c,i,
                        Integer.parseInt((String)flight.getSelectedItem()),
                        trip.getSelectedItem().toString());

                save(name.getText(), passport.getText(),
                        flight.getSelectedItem().toString(),
                        total,
                        trip.getSelectedItem().toString(),
                        a,c,i);

                JOptionPane.showMessageDialog(f,"Booking Successful!");

            } catch(Exception ex) {
                JOptionPane.showMessageDialog(f,"Error!");
            }
        });
    }

    void seatSelection(String flight) {
        JFrame f = new JFrame("Select Seat - Flight " + flight);
        f.setSize(400,400);
        f.setLayout(new GridLayout(5,4));

        for(int i=1;i<=20;i++) {
            String seat = "S" + i;
            JButton btn = new JButton(seat);

            if(isSeatBooked(seat, flight)) {
                btn.setEnabled(false);
                btn.setBackground(Color.RED);
            }

            btn.addActionListener(e -> {
                selectedSeat = seat;
                JOptionPane.showMessageDialog(f,
                        "Selected: " + seat + " (Flight " + flight + ")");
            });

            f.add(btn);
        }

        f.setVisible(true);
    }

    boolean isSeatBooked(String seat, String flight) {
        try {
            Connection con = getConnection();
            PreparedStatement ps = con.prepareStatement(
                    "SELECT * FROM bookings WHERE seat=? AND flight=?"
            );
            ps.setString(1, seat);
            ps.setString(2, flight);
            ResultSet rs = ps.executeQuery();
            if(rs.next()) return true;
            con.close();
        } catch(Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    double fare(int a, int c, int i, int f, String trip) {
        double base = 0;

        switch(f) {
            case 501: case 502: base = 4500; break;
            case 611: base = 7000; break;
            case 701: base = 12000; break;
        }

        double total = (a * base) + (c * base * 0.75) + (i * base * 0.5);

        if(trip.equals("Round-trip")) total *= 2;

        return total;
    }

    void save(String name, String passport, String flight,
              double total, String trip, int a, int c, int i) {

        try {
            Connection con = getConnection();

            String query = "INSERT INTO bookings(name, passport, flight, trip, adults, children, infants, seat, total) VALUES(?,?,?,?,?,?,?,?,?)";

            PreparedStatement ps = con.prepareStatement(query);

            ps.setString(1, name);
            ps.setString(2, passport);
            ps.setString(3, flight);
            ps.setString(4, trip);
            ps.setInt(5, a);
            ps.setInt(6, c);
            ps.setInt(7, i);
            ps.setString(8, selectedSeat);
            ps.setDouble(9, total);

            ps.executeUpdate();
            con.close();

        } catch(Exception e) {
            e.printStackTrace();
        }
    }

    void adminPanel() {
        JFrame f = new JFrame("Admin Panel");
        f.setSize(700,400);
        f.setLayout(new BorderLayout());

        String col[] = {"ID","Name","Passport","Flight","Trip","Adults","Children","Infants","Seat","Total"};
        DefaultTableModel model = new DefaultTableModel(col,0);
        JTable table = new JTable(model);

        JTextField searchField = new JTextField();
        JButton searchBtn = new JButton("Search");
        JButton deleteBtn = new JButton("Delete");

        JPanel top = new JPanel(new GridLayout(1,3));
        top.add(searchField);
        top.add(searchBtn);
        top.add(deleteBtn);

        f.add(top, BorderLayout.NORTH);
        f.add(new JScrollPane(table), BorderLayout.CENTER);

        try {
            Connection con = getConnection();
            Statement st = con.createStatement();
            ResultSet rs = st.executeQuery("SELECT * FROM bookings");

            while(rs.next()) {
                model.addRow(new Object[]{
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("passport"),
                        rs.getString("flight"),
                        rs.getString("trip"),
                        rs.getInt("adults"),
                        rs.getInt("children"),
                        rs.getInt("infants"),
                        rs.getString("seat"),
                        rs.getDouble("total")
                });
            }
            con.close();
        } catch(Exception e) {
            JOptionPane.showMessageDialog(f,"Error loading data");
        }

        searchBtn.addActionListener(e -> {
            try {
                model.setRowCount(0);

                Connection con = getConnection();
                PreparedStatement ps = con.prepareStatement(
                        "SELECT * FROM bookings WHERE passport=?");
                ps.setString(1, searchField.getText());

                ResultSet rs = ps.executeQuery();

                while(rs.next()) {
                    model.addRow(new Object[]{
                            rs.getInt("id"),
                            rs.getString("name"),
                            rs.getString("passport"),
                            rs.getString("flight"),
                            rs.getString("trip"),
                            rs.getInt("adults"),
                            rs.getInt("children"),
                            rs.getInt("infants"),
                            rs.getString("seat"),
                            rs.getDouble("total")
                    });
                }
                con.close();
            } catch(Exception ex) {
                JOptionPane.showMessageDialog(f,"Search Error");
            }
        });

        deleteBtn.addActionListener(e -> {
            try {
                Connection con = getConnection();

                PreparedStatement ps = con.prepareStatement(
                        "DELETE FROM bookings WHERE passport=?");
                ps.setString(1, searchField.getText());

                int rows = ps.executeUpdate();

                if(rows > 0)
                    JOptionPane.showMessageDialog(f,"Deleted!");
                else
                    JOptionPane.showMessageDialog(f,"Not Found!");

                con.close();
            } catch(Exception ex) {
                JOptionPane.showMessageDialog(f,"Delete Error");
            }
        });

        f.setVisible(true);
    }
}