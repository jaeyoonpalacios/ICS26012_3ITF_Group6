package clook;

import app.AlgorithmModule;
import javax.swing.JPanel;

/** Owner: Escaner, Alessandra Loraine */

public final class ClookModule implements AlgorithmModule {

    @Override
    public String getName() {
        return "C-LOOK";
    }

    @Override
    public String getCategory() {
        return "Disk";
    }

    @Override
    public JPanel createPanel(Runnable backToMenu) {
        return new ClookPanel(backToMenu);
    }
}
