package sjf;

/** Owner: Veracruz, Patricia Marie */

import app.AlgorithmModule;
import javax.swing.JPanel;

public final class SjfModule implements AlgorithmModule {

    @Override
    public String getName() {
        return "Shortest Job First (SJF)";
    }

    @Override
    public String getCategory() {
        return "CPU";
    }

    @Override
    public JPanel createPanel(Runnable backToMenu) {
        return new SjfPanel(backToMenu);
    }
}
