import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class RestaurantSwingApp {
    private static final String[] menuItems = {"Burger", "Pizza", "Shawarma", "Fries", "Cola"};
    private static final double[] prices = {5.0, 7.0, 3.5, 2.0, 1.5};
    private static final int[] quantities = new int[menuItems.length];

    private static JTextArea orderSummaryArea = new JTextArea(10, 30);
    private static JPanel menuPanel;

    public static void main(String[] args) {
        SwingUtilities.invokeLater(RestaurantSwingApp::createAndShowGUI);
    }

    private static void createAndShowGUI() {
        JFrame frame = new JFrame("🍽️ Zaid's Restaurant");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(900, 600);
        frame.setLocationRelativeTo(null);

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(new EmptyBorder(10, 10, 10, 10));

        // SEARCH BAR
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JTextField searchField = new JTextField(20);
        JButton searchButton = new JButton("🔍 Search");
        topPanel.add(new JLabel("Search Menu:"));
        topPanel.add(searchField);
        topPanel.add(searchButton);

        // MENU DISPLAY AREA
        menuPanel = new JPanel();
        menuPanel.setLayout(new BoxLayout(menuPanel, BoxLayout.Y_AXIS));
        JScrollPane menuScroll = new JScrollPane(menuPanel);
        menuScroll.setBorder(BorderFactory.createTitledBorder("Menu Items"));

        // ORDER SUMMARY AREA
        orderSummaryArea.setEditable(false);
        orderSummaryArea.setFont(new Font("Monospaced", Font.PLAIN, 13));
        JScrollPane summaryScroll = new JScrollPane(orderSummaryArea);
        summaryScroll.setBorder(BorderFactory.createTitledBorder("🛒 Cart Summary"));
        summaryScroll.setPreferredSize(new Dimension(300, 0));

        // BOTTOM BUTTONS
        JPanel bottomPanel = new JPanel();
        JButton contactButton = new JButton("Contact Us");
        JButton checkoutButton = new JButton("Checkout");
        JButton clearCartButton = new JButton("Clear Cart");

        bottomPanel.add(contactButton);
        bottomPanel.add(checkoutButton);
        bottomPanel.add(clearCartButton);

        // ADD EVERYTHING TO MAIN PANEL
        mainPanel.add(topPanel, BorderLayout.NORTH);
        mainPanel.add(menuScroll, BorderLayout.CENTER);
        mainPanel.add(summaryScroll, BorderLayout.EAST);
        mainPanel.add(bottomPanel, BorderLayout.SOUTH);

        frame.getContentPane().add(mainPanel);
        populateMenu(""); // show all items initially
        frame.setVisible(true);

        // SEARCH FUNCTIONALITY
        searchButton.addActionListener(e -> populateMenu(searchField.getText().trim().toLowerCase()));
        searchField.addKeyListener(new KeyAdapter() {
            public void keyPressed(KeyEvent ke) {
                if (ke.getKeyCode() == KeyEvent.VK_ENTER) {
                    populateMenu(searchField.getText().trim().toLowerCase());
                }
            }
        });

        // CONTACT BUTTON
        contactButton.addActionListener(e -> JOptionPane.showMessageDialog(frame,
                "📞 Phone: +962792341956\n✉️ Email: ZaidsRestaurant@email.com"));

        // CLEAR CART BUTTON
        clearCartButton.addActionListener(e -> {
            for (int i = 0; i < quantities.length; i++) {
                quantities[i] = 0;
            }
            orderSummaryArea.setText("");
            JOptionPane.showMessageDialog(frame, "🗑️ Cart cleared.");
        });

        // CHECKOUT BUTTON
        checkoutButton.addActionListener(e -> {
            StringBuilder summary = new StringBuilder("----- 🧾 ORDER SUMMARY -----\n");
            double total = 0;
            for (int i = 0; i < menuItems.length; i++) {
                if (quantities[i] > 0) {
                    double itemTotal = quantities[i] * prices[i];
                    summary.append(menuItems[i])
                           .append(" x").append(quantities[i])
                           .append(" = ").append(String.format("%.2f", itemTotal)).append(" JD\n");
                    total += itemTotal;
                }
            }

            if (total == 0) {
                JOptionPane.showMessageDialog(frame, "🛒 Your cart is empty!");
                return;
            }

            summary.append("\nTOTAL: ").append(String.format("%.2f", total)).append(" JD\n");
            JOptionPane.showMessageDialog(frame, summary.toString(), "Order Summary", JOptionPane.INFORMATION_MESSAGE);
        });
    }

    private static void populateMenu(String keyword) {
        menuPanel.removeAll();
        for (int i = 0; i < menuItems.length; i++) {
            String name = menuItems[i].toLowerCase();
            if (keyword.isEmpty() || name.contains(keyword)) {
                menuPanel.add(createMenuItemComponent(i));
            }
        }
        menuPanel.revalidate();
        menuPanel.repaint();
    }

    private static JPanel createMenuItemComponent(int index) {
        JPanel itemPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        itemPanel.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));
        itemPanel.setBackground(new Color(245, 245, 245));

        JLabel nameLabel = new JLabel(menuItems[index] + " - " + prices[index] + " JD");
        nameLabel.setFont(new Font("SansSerif", Font.BOLD, 14));

        JTextField qtyField = new JTextField("1", 3);
        qtyField.setToolTipText("Enter quantity");

        JButton addButton = new JButton("Add to Cart");
        addButton.setBackground(new Color(144, 238, 144));
        addButton.setForeground(Color.BLACK);

        // Mouse Listener: double click label = focus on quantity
        nameLabel.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    qtyField.requestFocus();
                }
            }
        });

        // Keyboard Listener: enter = add to cart
        qtyField.addKeyListener(new KeyAdapter() {
            public void keyPressed(KeyEvent ke) {
                if (ke.getKeyCode() == KeyEvent.VK_ENTER) {
                    addToCart(index, qtyField);
                }
            }
        });

        // Button Action
        addButton.addActionListener(e -> addToCart(index, qtyField));

        itemPanel.add(nameLabel);
        itemPanel.add(new JLabel("Qty:"));
        itemPanel.add(qtyField);
        itemPanel.add(addButton);

        return itemPanel;
    }

    private static void addToCart(int index, JTextField qtyField) {
        try {
            int qty = Integer.parseInt(qtyField.getText());
            if (qty <= 0) throw new NumberFormatException();
            quantities[index] += qty;
            orderSummaryArea.append(menuItems[index] + " x" + qty + " added to cart.\n");
            qtyField.setText("1");
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(null, "❌ Invalid quantity. Please enter a number > 0.");
        }
    }
}