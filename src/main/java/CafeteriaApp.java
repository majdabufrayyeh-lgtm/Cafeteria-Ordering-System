import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.*;

/** Swing desktop client for the Cafeteria Ordering System. */
public class CafeteriaApp extends JFrame {
    private final CafeteriaService service = new CafeteriaService();
    private CafeteriaDatabase database;
    private final DefaultTableModel menuModel = new DefaultTableModel(new Object[]{"ID","Item","Price (JOD)","Stock","Availability"},0){public boolean isCellEditable(int r,int c){return false;}};
    private final DefaultTableModel cartModel = new DefaultTableModel(new Object[]{"ID","Item","Qty","Line total"},0){public boolean isCellEditable(int r,int c){return false;}};
    private final JTable menuTable = new JTable(menuModel), cartTable = new JTable(cartModel);
    private final JLabel userLabel = new JLabel("Not signed in");
    private final JLabel subtotalLabel = new JLabel("Subtotal: 0.00 JOD");
    private final JTextArea ordersArea = new JTextArea();
    private final JTextField searchField = new JTextField(15);

    public CafeteriaApp(){
        super("Cafeteria Ordering System");
        try { database=new CafeteriaDatabase("cafeteria.db"); database.loadInto(service); database.sync(service); }
        catch(SQLException ex){JOptionPane.showMessageDialog(this,"Database connection failed: "+ex.getMessage(),"Database",JOptionPane.ERROR_MESSAGE);}
        setDefaultCloseOperation(EXIT_ON_CLOSE);setSize(920,620);setLocationRelativeTo(null);
        addWindowListener(new java.awt.event.WindowAdapter(){@Override public void windowClosing(java.awt.event.WindowEvent e){if(database!=null)try{database.close();}catch(SQLException ignored){}}});
        setLayout(new BorderLayout(10,10));
        JPanel top=new JPanel(new BorderLayout());top.setBorder(BorderFactory.createEmptyBorder(10,12,4,12));
        JLabel heading=new JLabel("Cafeteria Ordering System");heading.setFont(new Font("SansSerif",Font.BOLD,22));
        JPanel right=new JPanel(new FlowLayout(FlowLayout.RIGHT));right.add(userLabel);right.add(button("Login / Register",e->loginDialog()));right.add(button("Change Password",e->changePassword()));right.add(button("Logout",e->{service.logout();userLabel.setText("Not signed in");ordersArea.setText("");refreshAll();}));top.add(heading,BorderLayout.WEST);top.add(right,BorderLayout.EAST);add(top,BorderLayout.NORTH);
        JTabbedPane tabs=new JTabbedPane();tabs.addTab("Menu & Cart",customerPanel());tabs.addTab("My Orders",ordersPanel());tabs.addTab("Admin",adminPanel());add(tabs,BorderLayout.CENTER);
        refreshAll();
    }
    private JPanel customerPanel(){
        JPanel panel=new JPanel(new BorderLayout(8,8));JPanel search=new JPanel(new FlowLayout(FlowLayout.LEFT));search.add(new JLabel("Search (2–30 chars):"));search.add(searchField);search.add(button("Search",e->search()));search.add(button("Show All",e->refreshMenu()));panel.add(search,BorderLayout.NORTH);
        JSplitPane split=new JSplitPane(JSplitPane.HORIZONTAL_SPLIT,new JScrollPane(menuTable),new JScrollPane(cartTable));split.setResizeWeight(.58);panel.add(split,BorderLayout.CENTER);
        JPanel actions=new JPanel(new FlowLayout(FlowLayout.RIGHT));actions.add(button("Add Selected",e->addSelected()));actions.add(button("Update Qty",e->updateQty()));actions.add(button("Remove",e->removeSelected()));actions.add(button("Checkout",e->checkout()));actions.add(subtotalLabel);panel.add(actions,BorderLayout.SOUTH);return panel;
    }
    private JPanel ordersPanel(){
        JPanel p=new JPanel(new BorderLayout());ordersArea.setEditable(false);p.add(new JScrollPane(ordersArea),BorderLayout.CENTER);
        JPanel actions=new JPanel(new FlowLayout(FlowLayout.RIGHT));
        actions.add(button("Refresh History",e->{if(requireLogin())ordersArea.setText(orderText());}));
        actions.add(button("View Order",e->{if(!requireLogin())return;Integer id=askOrderId();if(id!=null)message(service.viewOrder(id));}));
        actions.add(button("Cancel Pending Order",e->cancelOrder()));
        actions.add(button("Pay for Order",e->payOrder()));
        actions.add(button("Rate Completed Order",e->rateOrder()));
        p.add(actions,BorderLayout.SOUTH);return p;
    }
    private JPanel adminPanel(){JPanel p=new JPanel(new GridLayout(0,2,10,10));p.setBorder(BorderFactory.createEmptyBorder(18,18,18,18));
        p.add(button("Add Menu Item",e->addMenuItem()));p.add(button("Update Stock",e->updateStock()));p.add(button("Deactivate Item",e->deactivateItem()));p.add(button("Update Order Status",e->updateStatus()));p.add(button("Sales Report",e->salesReport()));return p;}
    private JButton button(String text,java.util.function.Consumer<java.awt.event.ActionEvent> action){JButton b=new JButton(text);b.addActionListener(action::accept);return b;}
    private void refreshMenu(){menuModel.setRowCount(0);var items=service.listMenu(50);if(items.isEmpty())message("No items available");for(var m:items)menuModel.addRow(new Object[]{m.id,m.name,String.format(Locale.US,"%.2f",m.price),m.stock,m.isAvailable()?"Available":"Sold out"});}
    private void refreshCart(){cartModel.setRowCount(0);for(var en:service.getCart().entrySet()){var item=findItem(en.getKey());if(item!=null)cartModel.addRow(new Object[]{item.id,item.name,en.getValue(),String.format(Locale.US,"%.2f",item.price*en.getValue())});}subtotalLabel.setText(String.format(Locale.US,"Subtotal: %.2f JOD",service.getCartSubtotal()));}
    private CafeteriaService.MenuItem findItem(int id){for(var m:service.allMenuItems())if(m.id==id)return m;return null;}
    private void refreshAll(){refreshMenu();refreshCart();}
    private void search(){try{var results=service.searchMenuItems(searchField.getText());menuModel.setRowCount(0);if(results.isEmpty())message("No matching items");for(var m:results)menuModel.addRow(new Object[]{m.id,m.name,String.format(Locale.US,"%.2f",m.price),m.stock,m.isAvailable()?"Available":"Sold out"});}catch(Exception ex){error(ex.getMessage());}}
    private void addSelected(){int row=menuTable.getSelectedRow();if(row<0){error("Select a menu item first");return;}int id=(int)menuModel.getValueAt(row,0);String q=JOptionPane.showInputDialog(this,"Quantity (1–20):","1");if(q==null)return;try{message(service.addToCart(id,Integer.parseInt(q)));refreshCart();}catch(NumberFormatException ex){error("Enter a whole number");}}
    private void updateQty(){int row=cartTable.getSelectedRow();if(row<0){error("Select a cart item first");return;}int id=(int)cartModel.getValueAt(row,0);String q=JOptionPane.showInputDialog(this,"New quantity:",cartModel.getValueAt(row,2));if(q==null)return;try{message(service.updateCartQuantity(id,Integer.parseInt(q)));refreshCart();}catch(NumberFormatException ex){error("Enter a whole number");}}
    private void removeSelected(){int row=cartTable.getSelectedRow();if(row<0){error("Select a cart item first");return;}message(service.removeFromCart((int)cartModel.getValueAt(row,0)));refreshCart();}
    private void checkout(){
        if(!requireLogin())return;
        String code=JOptionPane.showInputDialog(this,"Discount code (leave blank to skip):");
        if(code!=null&&!code.isBlank()) message(service.applyDiscountCode(code,service.getCartSubtotal()));
        String[] types={"PICKUP","DINE-IN"};String type=(String)JOptionPane.showInputDialog(this,"Choose order type:","Checkout",JOptionPane.QUESTION_MESSAGE,null,types,types[0]);if(type==null)return;
        String result=service.placeOrder(type);message(result);persist();refreshAll();
    }
    private Integer askOrderId(){String value=JOptionPane.showInputDialog(this,"Order ID:");if(value==null)return null;try{return Integer.parseInt(value);}catch(NumberFormatException ex){error("Enter a valid order ID");return null;}}
    private void cancelOrder(){Integer id=askOrderId();if(id==null)return;message(service.cancelOrder(id));persist();}
    private void payOrder(){Integer id=askOrderId();if(id==null)return;String amount=JOptionPane.showInputDialog(this,"Amount paid (JOD):");if(amount==null)return;try{message(service.processPayment(id,Double.parseDouble(amount)));persist();}catch(NumberFormatException ex){error("Enter a valid amount");}}
    private void rateOrder(){Integer id=askOrderId();if(id==null)return;String value=JOptionPane.showInputDialog(this,"Rating (1–5):");if(value==null)return;try{message(service.rateCompletedOrder(id,Integer.parseInt(value)));persist();}catch(NumberFormatException ex){error("Enter a rating from 1 to 5");}}
    private String orderText(){return "ORDER HISTORY\n\n"+service.describeHistory(service.viewOrderHistory(20));}
    private boolean requireLogin(){if(!service.isSignedIn())loginDialog();return service.isSignedIn();}
    private void loginDialog(){JTextField email=new JTextField(),pass=new JPasswordField();Object[] fields={"Email",email,"Password",pass};if(JOptionPane.showConfirmDialog(this,fields,"Login",JOptionPane.OK_CANCEL_OPTION)!=JOptionPane.OK_OPTION)return;String result=service.login(email.getText(),pass.getText());if("Login successful".equals(result)){userLabel.setText("Signed in: "+service.getSignedInEmail());ordersArea.setText("");refreshAll();message(result);}else if("Invalid email or password".equals(result)){int create=JOptionPane.showConfirmDialog(this,"Login failed. Register a new customer account?","Register",JOptionPane.YES_NO_OPTION);if(create==JOptionPane.YES_OPTION)registerDialog();else error(result);}else error(result);}
    private void registerDialog(){JTextField name=new JTextField(),email=new JTextField(),pass=new JPasswordField();Object[] f={"Name",name,"Email",email,"Password (6–20 chars)",pass};if(JOptionPane.showConfirmDialog(this,f,"Register",JOptionPane.OK_CANCEL_OPTION)==JOptionPane.OK_OPTION){String result=service.register(name.getText(),email.getText(),pass.getText());message(result);if("Registration successful".equals(result)){userLabel.setText("Signed in: "+service.getSignedInEmail());ordersArea.setText("");refreshAll();persist();}}}
    private void addMenuItem(){JTextField n=new JTextField();JTextField price=new JTextField();Object[] f={"Item name",n,"Price (0.25–50 JOD)",price};if(JOptionPane.showConfirmDialog(this,f,"Add Item",JOptionPane.OK_CANCEL_OPTION)==JOptionPane.OK_OPTION)try{message(service.addMenuItem(n.getText(),Double.parseDouble(price.getText())));persist();refreshMenu();}catch(Exception ex){error(ex.getMessage());}}
    private void updateStock(){String id=JOptionPane.showInputDialog(this,"Item ID:");if(id==null)return;String qty=JOptionPane.showInputDialog(this,"Stock (0–500):");if(qty==null)return;try{message(service.updateItemStock(Integer.parseInt(id),qty));persist();refreshMenu();}catch(Exception ex){error("Enter valid whole numbers");}}
    private void deactivateItem(){String id=JOptionPane.showInputDialog(this,"Item ID:");if(id==null)return;String reason=JOptionPane.showInputDialog(this,"Reason (5–100 chars):");if(reason==null)return;try{message(service.deactivateMenuItem(Integer.parseInt(id),reason));persist();refreshMenu();}catch(Exception ex){error("Enter a valid item ID");}}
    private void updateStatus(){
        String id=JOptionPane.showInputDialog(this,"Order ID:");if(id==null)return;
        String[] statuses={"PREPARING","READY","COMPLETED"};
        String target=(String)JOptionPane.showInputDialog(this,"New status:","Update Order Status",JOptionPane.QUESTION_MESSAGE,null,statuses,statuses[0]);
        if(target==null)return;
        int prepMinutes=0;
        if("PREPARING".equals(target)){
            String prep=JOptionPane.showInputDialog(this,"Preparation minutes (1–60):");if(prep==null)return;
            try{prepMinutes=Integer.parseInt(prep);}catch(NumberFormatException ex){error("Enter valid preparation minutes");return;}
        }
        try{message(service.updateOrderStatus(Integer.parseInt(id),target,prepMinutes));persist();}
        catch(NumberFormatException ex){error("Enter a valid order ID");}
    }
    private void salesReport(){
        JTextField from=new JTextField(LocalDate.now().minusDays(6).toString()),to=new JTextField(LocalDate.now().toString());
        Object[] fields={"From (YYYY-MM-DD)",from,"To (YYYY-MM-DD), 1 to 31 days",to};
        if(JOptionPane.showConfirmDialog(this,fields,"Sales Report",JOptionPane.OK_CANCEL_OPTION)!=JOptionPane.OK_OPTION)return;
        try{message(service.viewSalesReport(LocalDate.parse(from.getText().trim()),LocalDate.parse(to.getText().trim())).toString());}
        catch(java.time.format.DateTimeParseException ex){error("Enter dates as YYYY-MM-DD");}
        catch(SecurityException|IllegalArgumentException ex){error(ex.getMessage());}
    }
    private void changePassword(){JPasswordField a=new JPasswordField(),b=new JPasswordField(),c=new JPasswordField();Object[] f={"Current password",a,"New password",b,"Confirm new password",c};if(JOptionPane.showConfirmDialog(this,f,"Change Password",JOptionPane.OK_CANCEL_OPTION)==JOptionPane.OK_OPTION){message(service.changePassword(a.getText(),b.getText(),c.getText()));persist();}}
    private void persist(){if(database!=null)try{database.sync(service);}catch(SQLException ex){error("Could not save database: "+ex.getMessage());}}
    private void message(String s){JOptionPane.showMessageDialog(this,s,"Cafeteria",JOptionPane.INFORMATION_MESSAGE);}private void error(String s){JOptionPane.showMessageDialog(this,s,"Cafeteria",JOptionPane.ERROR_MESSAGE);}
    public static void main(String[] args){SwingUtilities.invokeLater(()->new CafeteriaApp().setVisible(true));}
}
