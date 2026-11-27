package frontend;

import utils.Session;
import utils.Theme;

import javax.swing.*;
import java.awt.*;
import java.util.function.Supplier;

public class AppWindow {

    private static JFrame frame;
    private static Runnable current;   // knows how to rebuild whatever screen is showing

    public static JFrame getFrame() {
        return frame;
    }

    public static void start() {
        frame = new JFrame("Railway Reservation System");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(1260, 800);
        frame.setMinimumSize(new Dimension(1100, 700));
        frame.setLocationRelativeTo(null);
        showLogin();
        frame.setVisible(true);
    }

    // Called by the Light / Dark switch
    public static void toggleTheme() {
        Theme.toggle();
        current.run();
    }

    // ---------- navigation: one method per screen ----------

    public static void showLogin()        { showFull(LoginPanel::new); }
    public static void showRegister()     { showFull(RegisterPanel::new); }
    public static void showHome()         { showPage("Home", HomePanel::new); }
    public static void showSearch()       { showPage("Search Trains", SearchPanel::new); }
    public static void showAvailable()    { showPage("Search Trains", AvailableTrainsPanel::new); }
    public static void showSeats()        { showPage("Search Trains", SeatSelectionPanel::new); }
    public static void showPassengers()   { showPage("Search Trains", PassengerDetailsPanel::new); }
    public static void showConfirmation() { showPage("My Bookings", BookingConfirmationPanel::new); }
    public static void showBookings()     { showPage("My Bookings", BookingsPanel::new); }
    public static void showProfile()      { showPage("My Profile", ProfilePanel::new); }

    // ---------- layouts ----------

    // Login and Register: header on top, screen centred below
    private static void showFull(Supplier<JPanel> screen) {
        current = () -> showFull(screen);
        UI.Backdrop root = new UI.Backdrop(new BorderLayout());
        root.add(header(), BorderLayout.NORTH);
        root.add(screen.get(), BorderLayout.CENTER);
        setRoot(root);
    }

    // All other screens: header, sidebar on the left, scrolling content on the right
    private static void showPage(String active, Supplier<JPanel> screen) {
        current = () -> showPage(active, screen);
        UI.Backdrop root = new UI.Backdrop(new BorderLayout());
        root.add(header(), BorderLayout.NORTH);

        ScrollBody holder = new ScrollBody();
        holder.setBorder(BorderFactory.createEmptyBorder(4, 4, 24, 12));
        holder.add(screen.get(), BorderLayout.NORTH);

        JScrollPane scroll = new JScrollPane(holder,
                ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED,
                ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.setBorder(null);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.getViewport().setScrollMode(JViewport.SIMPLE_SCROLL_MODE);
        scroll.getVerticalScrollBar().setUnitIncrement(20);

        JPanel body = UI.panel(new BorderLayout(20, 0));
        body.setBorder(BorderFactory.createEmptyBorder(0, 24, 20, 12));
        body.add(sidebar(active), BorderLayout.WEST);
        body.add(scroll, BorderLayout.CENTER);
        root.add(body, BorderLayout.CENTER);
        setRoot(root);
    }

    private static void setRoot(JPanel root) {
        frame.setContentPane(root);
        frame.revalidate();
        frame.repaint();
    }

    private static JPanel header() {
        JPanel h = UI.panel(new BorderLayout());
        h.setBorder(BorderFactory.createEmptyBorder(14, 24, 10, 24));
        h.add(UI.label("Railway Reservation System", Theme.HEADING, Theme.WALNUT), BorderLayout.WEST);
        h.add(UI.themeToggle(), BorderLayout.EAST);
        return h;
    }

    private static JPanel sidebar(String active) {
        UI.Card c = new UI.Card(null, 20) {
            @Override
            public Dimension getPreferredSize() {
                return new Dimension(235, super.getPreferredSize().height);
            }
        };
        c.setLayout(new BoxLayout(c, BoxLayout.Y_AXIS));

        UI.put(c, UI.label("Signed in as", Theme.SMALL, Theme.MUTED), 0);
        UI.put(c, UI.label(Session.fullName.isEmpty() ? "Guest" : Session.fullName,
                Theme.BOLD.deriveFont(16f), Theme.WALNUT), 2);
        UI.put(c, UI.divider(), 16);

        addNav(c, "Home", active, AppWindow::showHome);
        addNav(c, "Search Trains", active, AppWindow::showSearch);
        addNav(c, "My Bookings", active, AppWindow::showBookings);
        addNav(c, "My Profile", active, AppWindow::showProfile);

        c.add(Box.createVerticalGlue());
        JButton logout = UI.button("Logout", UI.SECONDARY);
        logout.addActionListener(e -> logout());
        logout.setMaximumSize(new Dimension(Integer.MAX_VALUE, logout.getPreferredSize().height));
        UI.put(c, logout, 20);
        return c;
    }

    private static void addNav(JPanel c, String text, String active, Runnable action) {
        JButton b = UI.button(text, text.equals(active) ? UI.NAV_ACTIVE : UI.NAV);
        b.addActionListener(e -> action.run());
        b.setMaximumSize(new Dimension(Integer.MAX_VALUE, b.getPreferredSize().height));
        UI.put(c, b, 6);
    }

    private static void logout() {
        Session.fullName = "";
        Session.username = "";
        Session.email = "";
        Session.seats.clear();
        Session.train = null;
        showLogin();
    }

    // Lets the content follow the window width instead of scrolling sideways
    private static class ScrollBody extends JPanel implements Scrollable {
        ScrollBody() {
            super(new BorderLayout());
            setOpaque(false);
        }

        public Dimension getPreferredScrollableViewportSize() { return getPreferredSize(); }
        public int getScrollableUnitIncrement(Rectangle r, int orientation, int direction) { return 20; }
        public int getScrollableBlockIncrement(Rectangle r, int orientation, int direction) { return 120; }
        public boolean getScrollableTracksViewportWidth() { return true; }
        public boolean getScrollableTracksViewportHeight() { return false; }
    }
}