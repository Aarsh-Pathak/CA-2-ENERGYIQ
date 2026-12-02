import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

class Consumer {
    String n,
            mth;
    double u;

    Consumer() {
        this.n = "Unknown";
        this.mth = "N/A";
        this.u = 0;
    }

    Consumer(String n, String mth, double u) {
        this.n = n;
        this.mth = mth;
        this.u = u;
    }

    double bill() {
        return u * 5;
    }

    double limit() {
        return 500;
    }

    String type() {
        return "General";
    }

    boolean high() {
        return u > limit();
    }
}

class Home extends Consumer {
    Home(String n, String mth, double u) {
        super(n, mth, u);
    }

    double bill() {
        if (u <= 100)
            return u * 3;
        else if (u <= 300)
            return 300 + (u - 100) * 5;
        else
            return 1300 + (u - 300) * 7;
    }

    double limit() {
        return 300;
    }

    String type() {
        return "Home";
    }
}

class Shop extends Consumer {
    Shop(String n, String mth, double u) {
        super(n, mth, u);
    }

    double bill() {
        return u * 8;
    }

    double limit() {
        return 1000;
    }

    String type() {
        return "Shop";
    }
}

class Factory extends
        Consumer {
    Factory(String n, String mth, double u) {
        super(n, mth, u);
    }

    double bill() {
        return u * 10;
    }

    double limit() {
        return 5000;
    }

    String type() {
        return "Factory";
    }
}

public class EnergyIQ implements ActionListener {
    JFrame f;
    JTextField ntf, utf;
    JComboBox<String> tb, mb;
    JButton add, rep, cmp, clr;
    JTextArea ta;
    Consumer[] arr = new Consumer[100];
    int cnt = 0;
    String[] t = { "Home", "Shop", "Factory" };
    String[] m = { "Jan", "Feb", "Mar", "Apr",
            "May", "Jun", "Jul", "Aug", "Sep",
            "Oct", "Nov", "Dec" };

    EnergyIQ() {
        f = new JFrame("EnergyIQ");
        f.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        f.setLayout(null);
        f.setSize(600, 600);
        JLabel title = new JLabel("EnergyIQ - Power Use");
        title.setFont(new Font("Arial", Font.BOLD, 20));
        title.setBounds(110, 10, 400, 40);
        f.add(title);
        JLabel name = new JLabel("Name");
        name.setBounds(30, 70, 150, 30);
        f.add(name);
        ntf = new JTextField();
        ntf.setBounds(160, 70, 200, 30);
        f.add(ntf);
        JLabel type = new JLabel("Type");
        type.setBounds(30, 110, 150, 30);
        f.add(type);
        tb = new JComboBox<String>(t);
        tb.setBounds(160, 110, 200, 30);
        f.add(tb);
        JLabel mon = new JLabel("Month");
        mon.setBounds(30, 150, 150, 30);
        f.add(mon);
        mb = new JComboBox<String>(m);
        mb.setBounds(160, 150, 200, 30);
        f.add(mb);
        JLabel units = new JLabel("Units");
        units.setBounds(30, 190, 150, 30);
        f.add(units);
        utf = new JTextField();
        utf.setBounds(160, 190, 200, 30);
        f.add(utf);
        add = new JButton("Add");
        add.setBounds(30, 240, 120, 30);
        add.addActionListener(this);
        f.add(add);
        rep = new JButton("Report");
        rep.setBounds(160, 240, 120, 30);
        rep.addActionListener(this);
        f.add(rep);
        cmp = new JButton("Compare");
        cmp.setBounds(290, 240, 120, 30);
        cmp.addActionListener(this);
        f.add(cmp);
        clr = new JButton("Clear");
        clr.setBounds(420, 240, 120, 30);
        clr.addActionListener(this);
        f.add(clr);
        ta = new JTextArea();
        ta.setEditable(false);
        JScrollPane sp = new JScrollPane(ta);
        sp.setBounds(30, 290, 520, 250);
        f.add(sp);
        f.setVisible(true);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == add)
            addData();
        else if (e.getSource() == rep)
            report();
        else if (e.getSource() == cmp)
            compare();
        else if (e.getSource() == clr) {
            ntf.setText("");
            utf.setText("");
            ta.setText("");
        }
    }

    void check(String n, double u) throws Exception {
        if (n.isEmpty())
            throw new Exception("Enter a name");
        for (int i = 0; i < n.length(); i++) {
            if (Character.isDigit(n.charAt(i)))
                throw new Exception("No numbers in name");
        }
        if (u < 0)
            throw new Exception("Units cant be below 0");
        if (cnt == 100)
            throw new Exception("List is full");
    }

    void addData() {
        String n = ntf.getText();
        String typ = (String) tb.getSelectedItem();
        String mth = (String) mb.getSelectedItem();
        double u;
        try {
            u = Double.parseDouble(utf.getText());
            check(n, u);
            Consumer c;
            if (typ.equals("Home"))
                c = new Home(n, mth, u);
            else if (typ.equals("Shop"))
                c = new Shop(n, mth, u);
            else
                c = new Factory(n, mth, u);
            arr[cnt] = c;
            cnt++;
            String msg = "Added\nBill: Rs " + c.bill();
            if (c.high())
                msg = msg + "\nToo high! Limit is " + c.limit();
            JOptionPane.showMessageDialog(f, msg);
            utf.setText("");
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(f, "Units must be a number");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(f, ex.getMessage());
        }
    }

    void report() {
        if (cnt == 0) {
            JOptionPane.showMessageDialog(f, "No data yet");
            return;
        }
        double tot = 0, totb = 0;
        int hc = 0;
        Consumer max = arr[0];
        ta.setText("REPORT\n\n");
        for (int i = 0; i < cnt; i++) {
            Consumer c = arr[i];
            ta.append((i + 1) + ". " + c.n + ", " + c.type() + ", " + c.mth + ": " + c.u + " units, Rs " + c.bill());
            if (c.high()) {
                ta.append("  HIGH");
                hc++;
            }
            ta.append("\n");
            tot = tot + c.u;
            totb = totb + c.bill();
            if (c.u > max.u)
                max = c;
        }
        ta.append("\nTotal units: " + tot);
        ta.append("\nAverage: " + (tot / cnt));
        ta.append("\nTotal bill: Rs " + totb);
        ta.append("\nMost used: " + max.n + ", " + max.mth + ", " + max.u + " units");
        ta.append("\nHigh users: " + hc);
    }

    void compare() {
        String n = ntf.getText();
        if (n.isEmpty()) {
            JOptionPane.showMessageDialog(f, "Enter a name");
            return;
        }
        Consumer prev = null;
        ta.setText(n + "\n\n");
        for (int i = 0; i < cnt; i++) {
            if (arr[i].n.equals(n)) {
                ta.append(arr[i].mth + ": " + arr[i].u + " units");
                if (prev != null) {
                    double d = arr[i].u - prev.u;
                    if (d > 0)
                        ta.append("  up " + d);
                    else if (d < 0)
                        ta.append("  down " + (-d));
                    else
                        ta.append("  same");
                    if (arr[i].u > prev.u * 1.5)
                        ta.append("  big jump!");
                }
                ta.append("\n");
                prev = arr[i];
            }
        }
        if (prev == null)
            ta.setText("No data for " + n);
    }

    public static void main(String[] args) {
        new EnergyIQ();
    }
}
