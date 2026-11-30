package fcfs;

import app.AlgorithmModule;
import javax.swing.JPanel;

/** Owner: Calanoc, Maryrose Meagan */

public final class FcfsModule implements AlgorithmModule {

    @Override
    public String getName() {
        return "First-Come First-Served (FCFS)";
    }

    @Override
    public String getCategory() {
        return "CPU";
    }

    @Override
    public JPanel createPanel(Runnable backToMenu) {
        return new FcfsPanel(backToMenu);
    }
}
