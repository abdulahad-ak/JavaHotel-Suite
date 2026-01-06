import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.util.ArrayList;

class Food implements Serializable {
    int itemno;
    int quantity;
    float price;

    Food(int itemno, int quantity) {
        this.itemno = itemno;
        this.quantity = quantity;
        switch (itemno) {
            case 1: price = quantity * 50; break;
            case 2: price = quantity * 60; break;
            case 3: price = quantity * 70; break;
            case 4: price = quantity * 30; break;
        }
    }
}

class Singleroom implements Serializable {
    String name;
    String contact;
    String gender;
    ArrayList<Food> food = new ArrayList<>();

    Singleroom() {
        this.name = "";
    }
    Singleroom(String name, String contact, String gender) {
        this.name = name;
        this.contact = contact;
        this.gender = gender;
    }
}

class Doubleroom extends Singleroom implements Serializable {
    String name2;
    String contact2;
    String gender2;

    Doubleroom() {
        this.name = "";
        this.name2 = "";
    }
    Doubleroom(String name, String contact, String gender, String name2, String contact2, String gender2) {
        super(name, contact, gender);
        this.name2 = name2;
        this.contact2 = contact2;
        this.gender2 = gender2;
    }
}

class NotAvailable extends Exception {
    @Override
    public String toString() {
        return "Not Available!";
    }
}

class Holder implements Serializable {
    Doubleroom[] luxury_doublerrom = new Doubleroom[10];
    Doubleroom[] deluxe_doublerrom = new Doubleroom[20];
    Singleroom[] luxury_singleerrom = new Singleroom[10];
    Singleroom[] deluxe_singleerrom = new Singleroom[20];
}

class WriteHandler implements Runnable {
    Holder hotel_ob;
    WriteHandler(Holder hotel_ob) {
        this.hotel_ob = hotel_ob;
    }
    @Override
    public void run() {
        try {
            FileOutputStream fout = new FileOutputStream("backup");
            ObjectOutputStream oos = new ObjectOutputStream(fout);
            oos.writeObject(hotel_ob);
            oos.close();
            fout.close();
        } catch (Exception e) {
            System.out.println("Error in writing " + e);
        }
    }
}

public class HotelManagementSystem {
    private static Holder hotel_ob = new Holder();
    private static JFrame frame;
    private static JPanel mainPanel;
    private static CardLayout cardLayout;

    public static void main(String[] args) {
        loadData();
        initializeGUI();
    }

    private static void loadData() {
        try {
            File f = new File("backup");
            if (f.exists()) {
                FileInputStream fin = new FileInputStream(f);
                ObjectInputStream ois = new ObjectInputStream(fin);
                hotel_ob = (Holder) ois.readObject();
                ois.close();
                fin.close();
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Error loading data: " + e.getMessage());
        }
    }

    private static void initializeGUI() {
        frame = new JFrame("Hotel Management System");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(900, 650);
        frame.setMinimumSize(new Dimension(800, 600));

        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);

        createMainMenu();
        createRoomDetailsPanel();
        createAvailabilityPanel();
        createBookingPanel();
        createOrderPanel();
        createCheckoutPanel();

        frame.add(mainPanel);
        centerFrame();
        frame.setVisible(true);
    }

    private static void centerFrame() {
        Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
        frame.setLocation((screenSize.width - frame.getWidth()) / 2,
                         (screenSize.height - frame.getHeight()) / 2);
    }

    private static JButton createMenuButton(String text) {
        JButton button = new JButton(text);
        button.setFont(new Font("Arial", Font.PLAIN, 16));
        button.setPreferredSize(new Dimension(200, 60));
        return button;
    }

    private static void createMainMenu() {
        JPanel menuPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(15, 15, 15, 15);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel titleLabel = new JLabel("HOTEL MANAGEMENT SYSTEM", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        menuPanel.add(titleLabel, gbc);

        gbc.gridwidth = 1;
        gbc.gridy = 1;
        JButton roomDetailsBtn = createMenuButton("Room Details");
        roomDetailsBtn.addActionListener(e -> cardLayout.show(mainPanel, "RoomDetails"));
        menuPanel.add(roomDetailsBtn, gbc);

        gbc.gridx = 1;
        JButton availabilityBtn = createMenuButton("Check Availability");
        availabilityBtn.addActionListener(e -> cardLayout.show(mainPanel, "Availability"));
        menuPanel.add(availabilityBtn, gbc);

        gbc.gridx = 0;
        gbc.gridy = 2;
        JButton bookingBtn = createMenuButton("Book Room");
        bookingBtn.addActionListener(e -> cardLayout.show(mainPanel, "Booking"));
        menuPanel.add(bookingBtn, gbc);

        gbc.gridx = 1;
        JButton orderBtn = createMenuButton("Order Food");
        orderBtn.addActionListener(e -> cardLayout.show(mainPanel, "Order"));
        menuPanel.add(orderBtn, gbc);

        gbc.gridx = 0;
        gbc.gridy = 3;
        JButton checkoutBtn = createMenuButton("Checkout");
        checkoutBtn.addActionListener(e -> cardLayout.show(mainPanel, "Checkout"));
        menuPanel.add(checkoutBtn, gbc);

        gbc.gridx = 1;
        JButton exitBtn = createMenuButton("Exit");
        exitBtn.addActionListener(e -> {
            try {
                new Thread(new WriteHandler(hotel_ob)).start();
                System.exit(0);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(null, "Error saving data: " + ex.getMessage());
            }
        });
        menuPanel.add(exitBtn, gbc);

        mainPanel.add(menuPanel, "MainMenu");
    }

    private static void createRoomDetailsPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        
        JLabel titleLabel = new JLabel("Room Details", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 20));
        panel.add(titleLabel, BorderLayout.NORTH);
        
        JPanel roomTypesPanel = new JPanel(new GridLayout(4, 1, 10, 10));
        roomTypesPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        JTextArea luxuryDoubleArea = new JTextArea(
            "Luxury Double Room:\n" +
            "Number of double beds: 1\n" +
            "AC: Yes\n" +
            "Free breakfast: Yes\n" +
            "Charge per day: ₹4000"
        );
        styleRoomInfoTextArea(luxuryDoubleArea);
        
        JTextArea deluxeDoubleArea = new JTextArea(
            "Deluxe Double Room:\n" +
            "Number of double beds: 1\n" +
            "AC: No\n" +
            "Free breakfast: Yes\n" +
            "Charge per day: ₹3000"
        );
        styleRoomInfoTextArea(deluxeDoubleArea);
        
        JTextArea luxurySingleArea = new JTextArea(
            "Luxury Single Room:\n" +
            "Number of single beds: 1\n" +
            "AC: Yes\n" +
            "Free breakfast: Yes\n" +
            "Charge per day: ₹2200"
        );
        styleRoomInfoTextArea(luxurySingleArea);
        
        JTextArea deluxeSingleArea = new JTextArea(
            "Deluxe Single Room:\n" +
            "Number of single beds: 1\n" +
            "AC: No\n" +
            "Free breakfast: Yes\n" +
            "Charge per day: ₹1200"
        );
        styleRoomInfoTextArea(deluxeSingleArea);
        
        roomTypesPanel.add(luxuryDoubleArea);
        roomTypesPanel.add(deluxeDoubleArea);
        roomTypesPanel.add(luxurySingleArea);
        roomTypesPanel.add(deluxeSingleArea);
        
        panel.add(roomTypesPanel, BorderLayout.CENTER);
        
        JButton backBtn = new JButton("Back to Main Menu");
        backBtn.addActionListener(e -> cardLayout.show(mainPanel, "MainMenu"));
        panel.add(backBtn, BorderLayout.SOUTH);
        
        mainPanel.add(panel, "RoomDetails");
    }

    private static void styleRoomInfoTextArea(JTextArea textArea) {
        textArea.setEditable(false);
        textArea.setFont(new Font("Arial", Font.PLAIN, 14));
        textArea.setBackground(new Color(240, 240, 240));
        textArea.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Color.GRAY),
            BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));
    }

    private static void createAvailabilityPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        
        JLabel titleLabel = new JLabel("Room Availability", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 20));
        panel.add(titleLabel, BorderLayout.NORTH);
        
        JPanel roomTypesPanel = new JPanel(new GridLayout(4, 1, 10, 10));
        roomTypesPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        JButton luxuryDoubleBtn = new JButton("Check Luxury Double Room Availability");
        luxuryDoubleBtn.addActionListener(e -> showAvailability(1));
        
        JButton deluxeDoubleBtn = new JButton("Check Deluxe Double Room Availability");
        deluxeDoubleBtn.addActionListener(e -> showAvailability(2));
        
        JButton luxurySingleBtn = new JButton("Check Luxury Single Room Availability");
        luxurySingleBtn.addActionListener(e -> showAvailability(3));
        
        JButton deluxeSingleBtn = new JButton("Check Deluxe Single Room Availability");
        deluxeSingleBtn.addActionListener(e -> showAvailability(4));
        
        roomTypesPanel.add(luxuryDoubleBtn);
        roomTypesPanel.add(deluxeDoubleBtn);
        roomTypesPanel.add(luxurySingleBtn);
        roomTypesPanel.add(deluxeSingleBtn);
        
        panel.add(roomTypesPanel, BorderLayout.CENTER);
        
        JButton backBtn = new JButton("Back to Main Menu");
        backBtn.addActionListener(e -> cardLayout.show(mainPanel, "MainMenu"));
        panel.add(backBtn, BorderLayout.SOUTH);
        
        mainPanel.add(panel, "Availability");
    }

    private static void showAvailability(int roomType) {
        int count = 0;
        String roomName = "";
        
        switch (roomType) {
            case 1:
                for (int j = 0; j < 10; j++) {
                    if (hotel_ob.luxury_doublerrom[j] == null) count++;
                }
                roomName = "Luxury Double Room";
                break;
            case 2:
                for (int j = 0; j < hotel_ob.deluxe_doublerrom.length; j++) {
                    if (hotel_ob.deluxe_doublerrom[j] == null) count++;
                }
                roomName = "Deluxe Double Room";
                break;
            case 3:
                for (int j = 0; j < hotel_ob.luxury_singleerrom.length; j++) {
                    if (hotel_ob.luxury_singleerrom[j] == null) count++;
                }
                roomName = "Luxury Single Room";
                break;
            case 4:
                for (int j = 0; j < hotel_ob.deluxe_singleerrom.length; j++) {
                    if (hotel_ob.deluxe_singleerrom[j] == null) count++;
                }
                roomName = "Deluxe Single Room";
                break;
        }
        
        JOptionPane.showMessageDialog(frame, 
            "Number of " + roomName + " available: " + count, 
            "Availability", 
            JOptionPane.INFORMATION_MESSAGE);
    }

    private static void createBookingPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        
        JLabel titleLabel = new JLabel("Book a Room", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 20));
        panel.add(titleLabel, BorderLayout.NORTH);
        
        JPanel roomTypesPanel = new JPanel(new GridLayout(4, 1, 10, 10));
        roomTypesPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        JButton luxuryDoubleBtn = new JButton("Book Luxury Double Room");
        luxuryDoubleBtn.addActionListener(e -> bookRoom(1));
        
        JButton deluxeDoubleBtn = new JButton("Book Deluxe Double Room");
        deluxeDoubleBtn.addActionListener(e -> bookRoom(2));
        
        JButton luxurySingleBtn = new JButton("Book Luxury Single Room");
        luxurySingleBtn.addActionListener(e -> bookRoom(3));
        
        JButton deluxeSingleBtn = new JButton("Book Deluxe Single Room");
        deluxeSingleBtn.addActionListener(e -> bookRoom(4));
        
        roomTypesPanel.add(luxuryDoubleBtn);
        roomTypesPanel.add(deluxeDoubleBtn);
        roomTypesPanel.add(luxurySingleBtn);
        roomTypesPanel.add(deluxeSingleBtn);
        
        panel.add(roomTypesPanel, BorderLayout.CENTER);
        
        JButton backBtn = new JButton("Back to Main Menu");
        backBtn.addActionListener(e -> cardLayout.show(mainPanel, "MainMenu"));
        panel.add(backBtn, BorderLayout.SOUTH);
        
        mainPanel.add(panel, "Booking");
    }

    private static void bookRoom(int roomType) {
        StringBuilder availableRooms = new StringBuilder();
        int startRoom = 0;
        
        switch (roomType) {
            case 1:
                for (int j = 0; j < 10; j++) {
                    if (hotel_ob.luxury_doublerrom[j] == null) {
                        availableRooms.append(j + 1).append(", ");
                    }
                }
                startRoom = 1;
                break;
            case 2:
                for (int j = 0; j < hotel_ob.deluxe_doublerrom.length; j++) {
                    if (hotel_ob.deluxe_doublerrom[j] == null) {
                        availableRooms.append(j + 11).append(", ");
                    }
                }
                startRoom = 11;
                break;
            case 3:
                for (int j = 0; j < hotel_ob.luxury_singleerrom.length; j++) {
                    if (hotel_ob.luxury_singleerrom[j] == null) {
                        availableRooms.append(j + 31).append(", ");
                    }
                }
                startRoom = 31;
                break;
            case 4:
                for (int j = 0; j < hotel_ob.deluxe_singleerrom.length; j++) {
                    if (hotel_ob.deluxe_singleerrom[j] == null) {
                        availableRooms.append(j + 41).append(", ");
                    }
                }
                startRoom = 41;
                break;
        }
        
        if (availableRooms.length() == 0) {
            JOptionPane.showMessageDialog(frame, "No rooms available for this type", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        availableRooms.setLength(availableRooms.length() - 2);
        
        String roomNumberStr = JOptionPane.showInputDialog(frame, 
            "Available rooms: " + availableRooms.toString() + "\nEnter room number:", 
            "Book Room", JOptionPane.QUESTION_MESSAGE);
        
        if (roomNumberStr == null || roomNumberStr.trim().isEmpty()) {
            return;
        }
        
        try {
            int roomNumber = Integer.parseInt(roomNumberStr);
            int actualIndex;
            
            switch (roomType) {
                case 1:
                    actualIndex = roomNumber - 1;
                    if (actualIndex < 0 || actualIndex >= 10 || hotel_ob.luxury_doublerrom[actualIndex] != null) {
                        throw new NotAvailable();
                    }
                    break;
                case 2:
                    actualIndex = roomNumber - 11;
                    if (actualIndex < 0 || actualIndex >= 20 || hotel_ob.deluxe_doublerrom[actualIndex] != null) {
                        throw new NotAvailable();
                    }
                    break;
                case 3:
                    actualIndex = roomNumber - 31;
                    if (actualIndex < 0 || actualIndex >= 10 || hotel_ob.luxury_singleerrom[actualIndex] != null) {
                        throw new NotAvailable();
                    }
                    break;
                case 4:
                    actualIndex = roomNumber - 41;
                    if (actualIndex < 0 || actualIndex >= 20 || hotel_ob.deluxe_singleerrom[actualIndex] != null) {
                        throw new NotAvailable();
                    }
                    break;
            }
            
            JPanel customerPanel = new JPanel(new GridLayout(roomType < 3 ? 6 : 3, 2, 10, 10));
            customerPanel.add(new JLabel("Primary Guest Name:"));
            JTextField nameField = new JTextField();
            customerPanel.add(nameField);
            
            customerPanel.add(new JLabel("Contact Number:"));
            JTextField contactField = new JTextField();
            customerPanel.add(contactField);
            
            customerPanel.add(new JLabel("Gender:"));
            JTextField genderField = new JTextField();
            customerPanel.add(genderField);
            
            JTextField name2Field = null, contact2Field = null, gender2Field = null;
            
            if (roomType < 3) {
                customerPanel.add(new JLabel("Second Guest Name:"));
                name2Field = new JTextField();
                customerPanel.add(name2Field);
                
                customerPanel.add(new JLabel("Second Contact Number:"));
                contact2Field = new JTextField();
                customerPanel.add(contact2Field);
                
                customerPanel.add(new JLabel("Second Gender:"));
                gender2Field = new JTextField();
                customerPanel.add(gender2Field);
            }
            
            int result = JOptionPane.showConfirmDialog(frame, customerPanel, 
                "Enter Customer Details", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            
            if (result == JOptionPane.OK_OPTION) {
                String name = nameField.getText();
                String contact = contactField.getText();
                String gender = genderField.getText();
                
                if (name.isEmpty() || contact.isEmpty() || gender.isEmpty()) {
                    JOptionPane.showMessageDialog(frame, "Please fill all fields", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                
                switch (roomType) {
                    case 1:
                        String name2 = name2Field.getText();
                        String contact2 = contact2Field.getText();
                        String gender2 = gender2Field.getText();
                        
                        if (name2.isEmpty() || contact2.isEmpty() || gender2.isEmpty()) {
                            JOptionPane.showMessageDialog(frame, "Please fill all fields", "Error", JOptionPane.ERROR_MESSAGE);
                            return;
                        }
                        
                        hotel_ob.luxury_doublerrom[roomNumber - 1] = new Doubleroom(
                            name, contact, gender, name2, contact2, gender2);
                        break;
                    case 2:
                        name2 = name2Field.getText();
                        contact2 = contact2Field.getText();
                        gender2 = gender2Field.getText();
                        
                        if (name2.isEmpty() || contact2.isEmpty() || gender2.isEmpty()) {
                            JOptionPane.showMessageDialog(frame, "Please fill all fields", "Error", JOptionPane.ERROR_MESSAGE);
                            return;
                        }
                        
                        hotel_ob.deluxe_doublerrom[roomNumber - 11] = new Doubleroom(
                            name, contact, gender, name2, contact2, gender2);
                        break;
                    case 3:
                        hotel_ob.luxury_singleerrom[roomNumber - 31] = new Singleroom(name, contact, gender);
                        break;
                    case 4:
                        hotel_ob.deluxe_singleerrom[roomNumber - 41] = new Singleroom(name, contact, gender);
                        break;
                }
                
                JOptionPane.showMessageDialog(frame, "Room " + roomNumber + " booked successfully!", 
                    "Success", JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(frame, "Please enter a valid room number", "Error", JOptionPane.ERROR_MESSAGE);
        } catch (NotAvailable e) {
            JOptionPane.showMessageDialog(frame, "Room not available", "Error", JOptionPane.ERROR_MESSAGE);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(frame, "Error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private static void createOrderPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        
        JLabel titleLabel = new JLabel("Order Food", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 20));
        panel.add(titleLabel, BorderLayout.NORTH);
        
        JPanel contentPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        JLabel roomLabel = new JLabel("Room Number:");
        gbc.gridx = 0;
        gbc.gridy = 0;
        contentPanel.add(roomLabel, gbc);
        
        JTextField roomField = new JTextField(10);
        gbc.gridx = 1;
        contentPanel.add(roomField, gbc);
        
        JButton submitBtn = new JButton("Submit");
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.gridwidth = 2;
        contentPanel.add(submitBtn, gbc);
        
        panel.add(contentPanel, BorderLayout.CENTER);
        
        submitBtn.addActionListener(e -> {
            String roomStr = roomField.getText();
            if (roomStr.isEmpty()) {
                JOptionPane.showMessageDialog(frame, "Please enter a room number", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            try {
                int roomNum = Integer.parseInt(roomStr);
                int roomType = 0;
                int index = 0;
                
                if (roomNum >= 1 && roomNum <= 10) {
                    roomType = 1;
                    index = roomNum - 1;
                    if (hotel_ob.luxury_doublerrom[index] == null) {
                        throw new NotAvailable();
                    }
                } else if (roomNum >= 11 && roomNum <= 30) {
                    roomType = 2;
                    index = roomNum - 11;
                    if (hotel_ob.deluxe_doublerrom[index] == null) {
                        throw new NotAvailable();
                    }
                } else if (roomNum >= 31 && roomNum <= 40) {
                    roomType = 3;
                    index = roomNum - 31;
                    if (hotel_ob.luxury_singleerrom[index] == null) {
                        throw new NotAvailable();
                    }
                } else if (roomNum >= 41 && roomNum <= 60) {
                    roomType = 4;
                    index = roomNum - 41;
                    if (hotel_ob.deluxe_singleerrom[index] == null) {
                        throw new NotAvailable();
                    }
                } else {
                    JOptionPane.showMessageDialog(frame, "Invalid room number", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                
                orderFood(roomType, index);
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(frame, "Please enter a valid room number", "Error", JOptionPane.ERROR_MESSAGE);
            } catch (NotAvailable ex) {
                JOptionPane.showMessageDialog(frame, "Room not booked or invalid", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });
        
        JButton backBtn = new JButton("Back to Main Menu");
        backBtn.addActionListener(e -> cardLayout.show(mainPanel, "MainMenu"));
        panel.add(backBtn, BorderLayout.SOUTH);
        
        mainPanel.add(panel, "Order");
    }

    private static void orderFood(int roomType, int index) {
        JPanel orderPanel = new JPanel(new BorderLayout());
        
        JLabel titleLabel = new JLabel("Food Menu", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 20));
        orderPanel.add(titleLabel, BorderLayout.NORTH);
        
        JTextArea menuArea = new JTextArea(
            "1. Sandwich - ₹50\n" +
            "2. Pasta - ₹60\n" +
            "3. Noodles - ₹70\n" +
            "4. Coke - ₹30\n"
        );
        menuArea.setEditable(false);
        menuArea.setFont(new Font("Arial", Font.PLAIN, 16));
        menuArea.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        
        orderPanel.add(new JScrollPane(menuArea), BorderLayout.CENTER);
        
        JPanel inputPanel = new JPanel(new GridLayout(3, 2, 10, 10));
        inputPanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        
        inputPanel.add(new JLabel("Item Number:"));
        JTextField itemField = new JTextField();
        inputPanel.add(itemField);
        
        inputPanel.add(new JLabel("Quantity:"));
        JTextField quantityField = new JTextField();
        inputPanel.add(quantityField);
        
        JButton addBtn = new JButton("Add to Order");
        inputPanel.add(addBtn);
        
        JButton doneBtn = new JButton("Done Ordering");
        inputPanel.add(doneBtn);
        
        orderPanel.add(inputPanel, BorderLayout.SOUTH);
        
        JDialog dialog = new JDialog(frame, "Order Food", true);
        dialog.setSize(500, 400);
        dialog.setLocationRelativeTo(frame);
        dialog.add(orderPanel);
        
        addBtn.addActionListener(e -> {
            try {
                int itemNo = Integer.parseInt(itemField.getText());
                int quantity = Integer.parseInt(quantityField.getText());
                
                if (itemNo < 1 || itemNo > 4) {
                    JOptionPane.showMessageDialog(dialog, "Invalid item number (1-4 only)", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                
                if (quantity <= 0) {
                    JOptionPane.showMessageDialog(dialog, "Quantity must be positive", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                
                Food food = new Food(itemNo, quantity);
                
                switch (roomType) {
                    case 1: hotel_ob.luxury_doublerrom[index].food.add(food); break;
                    case 2: hotel_ob.deluxe_doublerrom[index].food.add(food); break;
                    case 3: hotel_ob.luxury_singleerrom[index].food.add(food); break;
                    case 4: hotel_ob.deluxe_singleerrom[index].food.add(food); break;
                }
                
                JOptionPane.showMessageDialog(dialog, "Item added to order!", "Success", JOptionPane.INFORMATION_MESSAGE);
                itemField.setText("");
                quantityField.setText("");
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(dialog, "Please enter valid numbers", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });
        
        doneBtn.addActionListener(e -> dialog.dispose());
        
        dialog.setVisible(true);
    }

    private static void createCheckoutPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        
        JLabel titleLabel = new JLabel("Checkout", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 20));
        panel.add(titleLabel, BorderLayout.NORTH);
        
        JPanel contentPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        JLabel roomLabel = new JLabel("Room Number:");
        gbc.gridx = 0;
        gbc.gridy = 0;
        contentPanel.add(roomLabel, gbc);
        
        JTextField roomField = new JTextField(10);
        gbc.gridx = 1;
        contentPanel.add(roomField, gbc);
        
        JButton submitBtn = new JButton("Submit");
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.gridwidth = 2;
        contentPanel.add(submitBtn, gbc);
        
        panel.add(contentPanel, BorderLayout.CENTER);
        
        submitBtn.addActionListener(e -> {
            String roomStr = roomField.getText();
            if (roomStr.isEmpty()) {
                JOptionPane.showMessageDialog(frame, "Please enter a room number", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            try {
                int roomNum = Integer.parseInt(roomStr);
                int roomType = 0;
                int index = 0;
                
                if (roomNum >= 1 && roomNum <= 10) {
                    roomType = 1;
                    index = roomNum - 1;
                    if (hotel_ob.luxury_doublerrom[index] == null) {
                        throw new NotAvailable();
                    }
                } else if (roomNum >= 11 && roomNum <= 30) {
                    roomType = 2;
                    index = roomNum - 11;
                    if (hotel_ob.deluxe_doublerrom[index] == null) {
                        throw new NotAvailable();
                    }
                } else if (roomNum >= 31 && roomNum <= 40) {
                    roomType = 3;
                    index = roomNum - 31;
                    if (hotel_ob.luxury_singleerrom[index] == null) {
                        throw new NotAvailable();
                    }
                } else if (roomNum >= 41 && roomNum <= 60) {
                    roomType = 4;
                    index = roomNum - 41;
                    if (hotel_ob.deluxe_singleerrom[index] == null) {
                        throw new NotAvailable();
                    }
                } else {
                    JOptionPane.showMessageDialog(frame, "Invalid room number", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                
                int confirm = JOptionPane.showConfirmDialog(frame, 
                    "Are you sure you want to checkout from room " + roomNum + "?", 
                    "Confirm Checkout", JOptionPane.YES_NO_OPTION);
                
                if (confirm == JOptionPane.YES_OPTION) {
                    generateBill(roomType, index, roomNum);
                    
                    switch (roomType) {
                        case 1: hotel_ob.luxury_doublerrom[index] = null; break;
                        case 2: hotel_ob.deluxe_doublerrom[index] = null; break;
                        case 3: hotel_ob.luxury_singleerrom[index] = null; break;
                        case 4: hotel_ob.deluxe_singleerrom[index] = null; break;
                    }
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(frame, "Please enter a valid room number", "Error", JOptionPane.ERROR_MESSAGE);
            } catch (NotAvailable ex) {
                JOptionPane.showMessageDialog(frame, "Room not booked or invalid", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });
        
        JButton backBtn = new JButton("Back to Main Menu");
        backBtn.addActionListener(e -> cardLayout.show(mainPanel, "MainMenu"));
        panel.add(backBtn, BorderLayout.SOUTH);
        
        mainPanel.add(panel, "Checkout");
    }

    private static void generateBill(int roomType, int index, int roomNum) {
        double amount = 0;
        String[] items = {"Sandwich", "Pasta", "Noodles", "Coke"};
        StringBuilder billText = new StringBuilder();
        
        billText.append("================================\n");
        billText.append("          HOTEL BILL          \n");
        billText.append("================================\n");
        billText.append("Room Number: ").append(roomNum).append("\n");
        
        switch (roomType) {
            case 1:
                amount += 4000;
                billText.append("Room Type: Luxury Double Room\n");
                billText.append("Room Charge: ₹4000\n");
                if (!hotel_ob.luxury_doublerrom[index].food.isEmpty()) {
                    billText.append("\nFood Charges:\n");
                    billText.append("Item       Quantity    Price\n");
                    billText.append("----------------------------\n");
                    for (Food food : hotel_ob.luxury_doublerrom[index].food) {
                        amount += food.price;
                        billText.append(String.format("%-10s %-10d ₹%.2f\n", 
                            items[food.itemno - 1], food.quantity, food.price));
                    }
                }
                break;
            case 2:
                amount += 3000;
                billText.append("Room Type: Deluxe Double Room\n");
                billText.append("Room Charge: ₹3000\n");
                if (!hotel_ob.deluxe_doublerrom[index].food.isEmpty()) {
                    billText.append("\nFood Charges:\n");
                    billText.append("Item       Quantity    Price\n");
                    billText.append("----------------------------\n");
                    for (Food food : hotel_ob.deluxe_doublerrom[index].food) {
                        amount += food.price;
                        billText.append(String.format("%-10s %-10d ₹%.2f\n", 
                            items[food.itemno - 1], food.quantity, food.price));
                    }
                }
                break;
            case 3:
                amount += 2200;
                billText.append("Room Type: Luxury Single Room\n");
                billText.append("Room Charge: ₹2200\n");
                if (!hotel_ob.luxury_singleerrom[index].food.isEmpty()) {
                    billText.append("\nFood Charges:\n");
                    billText.append("Item       Quantity    Price\n");
                    billText.append("----------------------------\n");
                    for (Food food : hotel_ob.luxury_singleerrom[index].food) {
                        amount += food.price;
                        billText.append(String.format("%-10s %-10d ₹%.2f\n", 
                            items[food.itemno - 1], food.quantity, food.price));
                    }
                }
                break;
            case 4:
                amount += 1200;
                billText.append("Room Type: Deluxe Single Room\n");
                billText.append("Room Charge: ₹1200\n");
                if (!hotel_ob.deluxe_singleerrom[index].food.isEmpty()) {
                    billText.append("\nFood Charges:\n");
                    billText.append("Item       Quantity    Price\n");
                    billText.append("----------------------------\n");
                    for (Food food : hotel_ob.deluxe_singleerrom[index].food) {
                        amount += food.price;
                        billText.append(String.format("%-10s %-10d ₹%.2f\n", 
                            items[food.itemno - 1], food.quantity, food.price));
                    }
                }
                break;
        }
        
        billText.append("\n----------------------------\n");
        billText.append(String.format("TOTAL AMOUNT: ₹%.2f\n", amount));
        billText.append("================================\n");
        billText.append("Thank you for staying with us!\n");
        
        JTextArea billArea = new JTextArea(billText.toString());
        billArea.setEditable(false);
        billArea.setFont(new Font("Monospaced", Font.PLAIN, 14));
        
        JOptionPane.showMessageDialog(frame, new JScrollPane(billArea), 
            "Bill for Room " + roomNum, JOptionPane.INFORMATION_MESSAGE);
    }
}