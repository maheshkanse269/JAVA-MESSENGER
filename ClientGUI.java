import javax.swing.*;
import java.awt.*;
import java.io.*;
import java.net.*;

public class ClientGUI extends JFrame {

    private JPanel chatPanel;
    private JScrollPane scrollPane;
    private JTextField inputField;
    private JButton sendButton;

    private Socket socket;
    private BufferedReader br;
    private PrintStream ps;

    public ClientGUI() {

        setTitle("Client Chat");
        setSize(450,550);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        chatPanel = new JPanel();
        chatPanel.setLayout(new BoxLayout(chatPanel,BoxLayout.Y_AXIS));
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

        connectServer();
    }

    private void connectServer()
    {

        try
        {

            socket = new Socket("localhost",1100);

            br = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            ps = new PrintStream(socket.getOutputStream());

            addMessage("Connected to Server",false);

            new Thread(() ->
            {

                try
                {

                    String msg;

                    while((msg = br.readLine()) != null)
                    {

                        addMessage(msg,true);

                    }

                }
                catch(Exception e)
                {

                    addMessage("Connection Closed",false);

                }

            }).start();

        }
        catch(Exception e)
        {

            addMessage("Server not found",false);

        }

    }

    private void sendMessage()
    {

        String msg = inputField.getText();

        if(!msg.isEmpty())
        {

            ps.println(msg);

            addMessage(msg,false);

            inputField.setText("");

        }

    }

    private void addMessage(String message, boolean isServer)
    {

        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBackground(Color.WHITE);

        JLabel label = new JLabel("<html><p style='width:150px'>" + message + "</p></html>");
        label.setBorder(BorderFactory.createEmptyBorder(10,10,10,10));
        label.setOpaque(true);

        if(isServer)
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

    public static void main(String[] args)
    {

        new ClientGUI();

    }
}