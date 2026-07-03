import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.HashMap;

public class ChatGUI extends JFrame implements ActionListener {

    JTextArea chatArea;
    JTextField inputField;
    JButton sendButton;

    ChatBot bot;

    public ChatGUI() {

        KnowledgeBase kb = new KnowledgeBase();
        HashMap<String, String> data = kb.loadResponses();

        bot = new ChatBot(data);

        setTitle("AI ChatBot");
        setSize(500,500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        chatArea = new JTextArea();
        chatArea.setEditable(false);

        JScrollPane scrollPane = new JScrollPane(chatArea);

        inputField = new JTextField();

        sendButton = new JButton("Send");
        sendButton.addActionListener(this);

        JPanel panel = new JPanel(new BorderLayout());

        panel.add(inputField, BorderLayout.CENTER);
        panel.add(sendButton, BorderLayout.EAST);

        add(scrollPane, BorderLayout.CENTER);
        add(panel, BorderLayout.SOUTH);

        chatArea.append("Bot : Hello! Ask me anything.\n\n");

        setVisible(true);
    }

    @Override
    public void actionPerformed(ActionEvent e) {

        String userMessage = inputField.getText();

        if(userMessage.isEmpty())
            return;

        chatArea.append("You : " + userMessage + "\n");

        String reply = bot.getResponse(userMessage);

        chatArea.append("Bot : " + reply + "\n\n");

        inputField.setText("");
    }

}