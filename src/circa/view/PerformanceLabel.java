package circa.view;

import circa.performance.RunStats;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.JLabel;

  
public class PerformanceLabel extends JLabel implements Themed {
    public PerformanceLabel() {
        setOpaque(true);
        applyTheme();
        showStats(RunStats.none());
    }

    @Override
    public void applyTheme() {
        setBackground(Theme.surface());
        setForeground(Theme.muted());
        setFont(getFont().deriveFont(Font.PLAIN, 12f));
        setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(Theme.line()),
                BorderFactory.createEmptyBorder(3, 8, 3, 8)));
    }

    public void showStats(RunStats stats) {
        setText("Performance: " + stats.summary());
        setToolTipText(stats.details());
    }
}
