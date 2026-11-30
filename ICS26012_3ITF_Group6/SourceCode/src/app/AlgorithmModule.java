package app;

import javax.swing.JPanel;

public interface AlgorithmModule {

    String getName();

    String getCategory();

    JPanel createPanel(Runnable backToMenu);
}
