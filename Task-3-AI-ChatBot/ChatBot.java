import java.util.HashMap;

public class ChatBot {

    private HashMap<String, String> knowledge;

    public ChatBot(HashMap<String, String> knowledge) {
        this.knowledge = knowledge;
    }

    public String getResponse(String message) {

        message = message.toLowerCase();

        for (String key : knowledge.keySet()) {

            if (message.contains(key.toLowerCase())) {
                return knowledge.get(key);
            }
        }

        return "Sorry! I don't understand. Please ask another question.";
    }
}