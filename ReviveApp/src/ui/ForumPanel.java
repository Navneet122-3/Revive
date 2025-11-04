package ui;

import model.Database;
import model.DatabaseHelper;
import javax.swing.*;
import java.awt.*;
import java.util.List;

public class ForumPanel extends GradientPanel {
    private DefaultListModel<String> listModel;
    private JList<String> list;
    
    public ForumPanel() {
        setLayout(new BorderLayout(8,8));

        JLabel title = new JLabel("Community Forum");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 18f));
        add(title, BorderLayout.NORTH);

        listModel = new DefaultListModel<>();
        list = new JList<>(listModel);
        add(new JScrollPane(list), BorderLayout.CENTER);
        
        // Load existing posts from database
        loadForumPosts();

        JPanel compose = new RoundedPanel(new BorderLayout(), 12);
        compose.setBackground(new Color(255,255,255,230));
        JTextArea postArea = new JTextArea(4, 40);
        compose.add(new JScrollPane(postArea), BorderLayout.CENTER);
        
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.setOpaque(false);
        
        JButton refreshBtn = new JButton("Refresh");
        refreshBtn.addActionListener(e -> loadForumPosts());
        buttonPanel.add(refreshBtn);
        
        JButton postBtn = new JButton("Post");
        postBtn.addActionListener(e -> {
            String text = postArea.getText().trim();
            if (!text.isEmpty()) {
                String author = Database.getCurrentUserName();
                if (author == null) author = "Anonymous";
                
                // Insert post into database
                int postId = Database.insertForumPost(author, text);
                if (postId > 0) {
                    // Reload posts from database to show the new post
                    loadForumPosts();
                    postArea.setText("");
                    JOptionPane.showMessageDialog(this, "Post published successfully!");
                } else {
                    JOptionPane.showMessageDialog(this, "Failed to publish post. Please try again.", 
                        "Error", JOptionPane.ERROR_MESSAGE);
                }
            } else {
                JOptionPane.showMessageDialog(this, "Please enter some text to post.");
            }
        });
        buttonPanel.add(postBtn);
        
        compose.add(buttonPanel, BorderLayout.SOUTH);

        add(compose, BorderLayout.SOUTH);
    }
    
    /**
     * Loads forum posts from the database and displays them in the list.
     */
    public void loadForumPosts() {
        listModel.clear();
        
        List<DatabaseHelper.ForumPost> posts = Database.getAllForumPosts();
        
        if (posts.isEmpty()) {
            listModel.addElement("[System] Welcome post: Share observations about villages here.");
            listModel.addElement("[System] No posts yet. Be the first to post!");
        } else {
            for (DatabaseHelper.ForumPost post : posts) {
                String displayText = String.format("[%s] %s", post.author, post.content);
                listModel.addElement(displayText);
            }
        }
    }
}
