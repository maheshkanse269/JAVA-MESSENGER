import javax.swing.*;
import java.awt.*;
import java.io.*;
import java.net.*;

public class ServerGUI extends JFrame {

    private JPanel chatPanel;
    private JScrollPane scrollPane;
    private JTextField inputField;
    private JButton sendButton;

    private ServerSocket ss;
    private Socket s;
    private BufferedReader br;
    private PrintStream ps;

    public ServerGUI() {

        setTitle("Server Chat");
        setSize(450,550);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        chatPanel = new JPanel();
        chatPanel.setLayout(new BoxLayout(chatPanel, BoxLayout.Y_AXIS));
        chatPanel.setBackground(Color.WHITE);

        scrollPane = new JScrollPane(chatPanel);
        add(scrollPane,BorderLayout.CENTER);

        JPanel bottom = new JPanel(new BorderLayout());

        inputField = new JTextField();
        sendButton = new JButton("Send");

        bottom.add(inputField,BorderLayout.CENTER);
        bottom.add(sendButton,BorderLayout.EAST);

        add(bottom,BorderLayout.SOUTH);

        sendButton.addActionListener(e->sendMessage());
        inputField.addActionListener(e->sendMessage());

        setVisible(true);

        startServer();
    }

    private void startServer() {

        new Thread(() -> {

            try {

                addMessage("Server Started...",false);

                ss = new ServerSocket(1100);

                addMessage("Waiting for client...",false);

                s = ss.accept();

                addMessage("Client Connected!",false);

                br = new BufferedReader(new InputStreamReader(s.getInputStream()));
                ps = new PrintStream(s.getOutputStream());

                String msg;

                while((msg = br.readLine()) != null)
                {

                    addMessage(msg,true);

                    if(msg.equalsIgnoreCase("gn"))
                    {
                        break;
                    }
                }

            }
            catch(Exception e)
            {
                addMessage("Error : "+e.getMessage(),false);
            }

        }).start();
    }

    private void sendMessage() {

        String msg = inputField.getText();

        if(!msg.isEmpty())
        {
            ps.println(msg);

            addMessage(msg,false);

            inputField.setText("");
        }
    }

    private void addMessage(String message, boolean isClient)
    {

        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBackground(Color.WHITE);

        JLabel label = new JLabel("<html><p style='width:150px'>" + message + "</p></html>");
        label.setBorder(BorderFactory.createEmptyBorder(10,10,10,10));
        label.setOpaque(true);

        if(isClient)
        {
            label.setBackground(new Color(220,248,198));
            wrapper.add(label,BorderLayout.WEST);
        }
        else
        {
            label.setBackground(new Color(230,230,230));
            wrapper.add(label,BorderLayout.EAST);
        }

        chatPanel.add(wrapper);
        chatPanel.revalidate();

        JScrollBar vertical = scrollPane.getVerticalScrollBar();
        vertical.setValue(vertical.getMaximum());
    }

    public static void main(String[] args) {

        new ServerGUI();
    }
}