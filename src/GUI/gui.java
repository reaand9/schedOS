package GUI;

import CPUScheduling.PRIO.Main_PRIO;
import CPUScheduling.SJF.Main_SJF;
import DiskManagement.SCAN.Main_SCAN;
import DiskManagement.SSTF.Main_SSTF;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.AffineTransform;
import java.awt.geom.Ellipse2D;
import java.awt.geom.GeneralPath;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.net.URL;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class gui extends JFrame {

	// Swiss-Minimalist Editorial Palette
	private static final Color BG_CANVAS = new Color(247, 248, 250);
	private static final Color BG_SURFACE = new Color(255, 255, 255, 238);
	private static final Color BG_PILL = new Color(238, 240, 244, 235);
	private static final Color BORDER_HAIRLINE = new Color(226, 230, 236);
	private static final Color INK_PRIMARY = new Color(13, 17, 23);
	private static final Color INK_PRIMARY_HOVER = new Color(36, 41, 47);
	private static final Color INK_SECONDARY = new Color(101, 109, 118);
	private static final Color INK_TERTIARY = new Color(140, 149, 159);
	private static final Color ACCENT_PERIWINKLE = new Color(199, 214, 243);
	private static final Color ACCENT_PERIWINKLE_HOVER = new Color(180, 200, 238);
	private static final Color ACCENT_COBALT = new Color(37, 99, 235);
	private static final Color ACCENT_TEAL = new Color(13, 148, 136);

	// Layout components
	private final CardLayout cardLayout;
	private final JPanel mainContentPanel;

	// SJF input, KPI & output components
	private JTextField txtSjfPids;
	private JTextField txtSjfArrivals;
	private JTextField txtSjfBursts;
	private JLabel lblKpiAvgWait;
	private JLabel lblKpiAvgTat;
	private JLabel lblKpiTotalTime;
	private JTextArea txtSjfOutput;
	private SjfGanttPanel sjfGanttPanel;

	// PRIO input, KPI & output components
	private JTextField txtPrioPids;
	private JTextField txtPrioArrivals;
	private JTextField txtPrioBursts;
	private JTextField txtPrioPriorities;
	private JCheckBox chkPrioPreemptive;
	private JLabel lblPrioKpiAvgWait;
	private JLabel lblPrioKpiAvgTat;
	private JLabel lblPrioKpiAvgRt = new JLabel("—");
	private JLabel lblPrioKpiTotalTime;
	private JTextArea txtPrioOutput;
	private PrioGanttPanel prioGanttPanel;

	// SCAN input components
	private JTextField txtDiskSize;
	private JTextField txtInitialHead;
	private JComboBox<String> cmbDirection;
	private JTextField txtRequests;

	// SCAN KPI & output components
	private JLabel lblKpiTotalMovement;
	private JLabel lblKpiAvgSeek;
	private JLabel lblKpiTotalStops;
	private JTextArea txtScanOutput;
	private HeadGraphPanel graphPanel;

	// SSTF input, KPI & output components
	private JTextField txtSstfDiskSize;
	private JTextField txtSstfInitialHead;
	private JTextField txtSstfRequests;
	private JLabel lblSstfKpiTotalMovement;
	private JLabel lblSstfKpiAvgSeek;
	private JLabel lblSstfKpiTotalStops;
	private JTextArea txtSstfOutput;
	private HeadGraphPanel sstfGraphPanel;

	public gui() {
		System.setProperty("awt.useSystemAAFontSettings", "on");
		System.setProperty("swing.aatext", "true");

		setTitle("ICS26012 — CPU & Disk Scheduling Simulator");
		setSize(1160, 800);
		setMinimumSize(new Dimension(980, 680));
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setLocationRelativeTo(null);

		// Overall background wrapper rendering cpu.jpg across EVERY screen
		CircuitBackgroundPanel backgroundWrapper = new CircuitBackgroundPanel();
		backgroundWrapper.setLayout(new BorderLayout());

		cardLayout = new CardLayout();
		mainContentPanel = new JPanel(cardLayout);
		mainContentPanel.setOpaque(false);

		mainContentPanel.add(createMainMenuPanel(), "MENU");
		mainContentPanel.add(createSjfPanel(), "SJF");
		mainContentPanel.add(createPrioPanel(), "PRIO");
		mainContentPanel.add(createScanPanel(), "SCAN");
		mainContentPanel.add(createSSTFPanel(), "SSTF");
		mainContentPanel.add(createAboutPanel(), "ABOUT");
		mainContentPanel.add(createPlaceholderPanel(), "PLACEHOLDER");

		backgroundWrapper.add(mainContentPanel, BorderLayout.CENTER);
		setContentPane(backgroundWrapper);
		cardLayout.show(mainContentPanel, "MENU");
	}

	// =========================================================
	// OVERALL BACKGROUND PANEL 
	// =========================================================
	private static class CircuitBackgroundPanel extends JPanel {
		private final BufferedImage bgImage;

		public CircuitBackgroundPanel() {
			bgImage = loadBackgroundImage();
		}

		private BufferedImage loadBackgroundImage() {
			try {
				URL res = gui.class.getResource("/GUI/cpu.jpg");
				if (res != null) return ImageIO.read(res);

				res = gui.class.getResource("cpu.jpg");
				if (res != null) return ImageIO.read(res);

				String[] paths = {
					"src/GUI/cpu.jpg",
					"GUI/cpu.jpg",
					"cpu.jpg",
					"assets/cpu.jpg",
					"images/cpu.jpg"
				};
				for (String p : paths) {
					File f = new File(p);
					if (f.exists()) return ImageIO.read(f);
				}
			} catch (Exception ignored) {
			}
			return null;
		}

		@Override
		protected void paintComponent(Graphics g) {
			super.paintComponent(g);
			Graphics2D g2 = (Graphics2D) g.create();
			g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
			g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);

			int w = getWidth();
			int h = getHeight();

			if (bgImage != null) {
				double imgAspect = (double) bgImage.getWidth() / bgImage.getHeight();
				double panelAspect = (double) w / Math.max(1, h);

				int drawW, drawH, drawX, drawY;
				if (panelAspect > imgAspect) {
					drawW = w;
					drawH = (int) (w / imgAspect);
					drawX = 0;
					drawY = (h - drawH) / 2;
				} else {
					drawH = h;
					drawW = (int) (h * imgAspect);
					drawX = (w - drawW) / 2;
					drawY = 0;
				}
				g2.drawImage(bgImage, drawX, drawY, drawW, drawH, null);
			} else {
				GradientPaint bgGrad = new GradientPaint(
						w * 0.45f, h * 0.25f, Color.WHITE,
						w, h, new Color(238, 240, 243));
				g2.setPaint(bgGrad);
				g2.fillRect(0, 0, w, h);

				g2.setStroke(new BasicStroke(1.3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
				int lines = 14;
				for (int i = 0; i < lines; i++) {
					float alpha = Math.max(0.12f, 0.42f - (i * 0.02f));
					g2.setColor(new Color(148, 156, 168, (int) (alpha * 255)));

					double startX = w * (0.12 + i * 0.065);
					double startY = h;
					double bend1X = startX + w * 0.16;
					double bend1Y = startY - h * 0.11;
					double bend2X = bend1X + w * 0.07;
					double bend2Y = bend1Y - h * 0.015;
					double endX = bend2X + w * 0.22;
					double endY = bend2Y - h * 0.15;

					GeneralPath trace = new GeneralPath();
					trace.moveTo(startX, startY);
					trace.lineTo(bend1X, bend1Y);
					trace.lineTo(bend2X, bend2Y);
					trace.lineTo(endX, endY);
					g2.draw(trace);

					if (i % 2 == 0) {
						g2.fill(new Ellipse2D.Double(endX - 3, endY - 3, 6, 6));
					} else {
						g2.setColor(Color.WHITE);
						g2.fill(new Ellipse2D.Double(endX - 3, endY - 3, 6, 6));
						g2.setColor(new Color(148, 156, 168, (int) (alpha * 255)));
						g2.draw(new Ellipse2D.Double(endX - 3, endY - 3, 6, 6));
					}
				}
			}

			g2.dispose();
		}
	}

	// =========================================================
	// DISK PLATTER DIAGRAM PANEL (Loads disk.png + Vector Fallback)
	// =========================================================
	private static class DiskDiagramPanel extends JPanel {
		private final BufferedImage diagramImage;

		public DiskDiagramPanel() {
			setOpaque(false);
			diagramImage = loadDiagramImage();
		}

		private BufferedImage loadDiagramImage() {
			String[] resourceNames = {
				"/GUI/disk.png", "/GUI/disk_diagram.png",
				"disk.png", "disk_diagram.png"
			};
			try {
				for (String r : resourceNames) {
					URL res = gui.class.getResource(r);
					if (res != null) return ImageIO.read(res);
				}
				String[] filePaths = {
					"src/GUI/disk.png", "GUI/disk.png", "disk.png",
					"src/GUI/disk_diagram.png", "disk_diagram.png"
				};
				for (String p : filePaths) {
					File f = new File(p);
					if (f.exists()) return ImageIO.read(f);
				}
			} catch (Exception ignored) {
			}
			return null;
		}

		@Override
		protected void paintComponent(Graphics g) {
			super.paintComponent(g);
			Graphics2D g2 = (Graphics2D) g.create();
			g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
			g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);

			int w = getWidth();
			int h = getHeight();
			if (w <= 10 || h <= 10) {
				g2.dispose();
				return;
			}

			// Clean white rounded frame for disk.png
			g2.setColor(Color.WHITE);
			g2.fill(new RoundRectangle2D.Float(0, 0, w - 1, h - 1, 12, 12));
			g2.setColor(BORDER_HAIRLINE);
			g2.draw(new RoundRectangle2D.Float(0, 0, w - 1, h - 1, 12, 12));

			if (diagramImage != null) {
				int pad = 6;
				int availW = w - pad * 2;
				int availH = h - pad * 2;
				double scale = Math.min(
						(double) availW / diagramImage.getWidth(),
						(double) availH / diagramImage.getHeight());
				int drawW = (int) (diagramImage.getWidth() * scale);
				int drawH = (int) (diagramImage.getHeight() * scale);
				int drawX = (w - drawW) / 2;
				int drawY = (h - drawH) / 2;
				g2.drawImage(diagramImage, drawX, drawY, drawW, drawH, null);
			} else {
				// Vector fallback matching disk.png if file is not yet in src/GUI/
				int cx = w / 2 - 12;
				int platterW = Math.min(130, w - 120);
				int platterH = 26;
				int[] ys = { (int) (h * 0.25), (int) (h * 0.50), (int) (h * 0.75) };

				Stroke dashed = new BasicStroke(1f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_BEVEL, 0, new float[]{3}, 0);
				g2.setStroke(dashed);
				g2.setColor(INK_TERTIARY);
				g2.drawLine(cx - platterW / 2, ys[0], cx - platterW / 2, ys[2]);
				g2.drawLine(cx + platterW / 2, ys[0], cx + platterW / 2, ys[2]);

				g2.setStroke(new BasicStroke(1.2f));
				for (int y : ys) {
					g2.setColor(BG_CANVAS);
					g2.fillOval(cx - platterW / 2, y - platterH / 2, platterW, platterH);
					g2.setColor(INK_PRIMARY);
					g2.drawOval(cx - platterW / 2, y - platterH / 2, platterW, platterH);
					g2.drawOval(cx - platterW / 4, y - platterH / 4, platterW / 2, platterH / 2);
				}

				int armX = cx + platterW / 2 + 16;
				g2.setColor(new Color(203, 213, 225));
				g2.fillRect(armX, ys[0] - 10, 6, ys[2] - ys[0] + 18);
				g2.setColor(INK_PRIMARY);
				g2.drawRect(armX, ys[0] - 10, 6, ys[2] - ys[0] + 18);

				for (int i = 0; i < 2; i++) {
					g2.drawLine(cx + 16, ys[i] - 3, armX, ys[i] - 3);
					g2.fillRect(cx + 12, ys[i] - 5, 8, 4);
				}

				g2.setFont(new Font("SansSerif", Font.PLAIN, 9));
				g2.setColor(INK_SECONDARY);
				g2.drawString("Platter / Track", 10, ys[0] + 3);
				g2.drawString("Cylinder", 10, (ys[1] + ys[2]) / 2);
				g2.drawString("R/W Head", armX - 18, ys[0] - 14);
				g2.drawString("Spindle", armX - 10, ys[2] + 3);
			}

			g2.dispose();
		}
	}

	// =========================================================
	// 1. SWISS-MINIMALIST HERO MAIN MENU
	// =========================================================
	private JPanel createMainMenuPanel() {
		JPanel root = new JPanel(new BorderLayout());
		root.setOpaque(false);

		// --- Top Announcement Ribbon ---
		JPanel announcementBar = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 7)) {
			@Override
			protected void paintComponent(Graphics g) {
				Graphics2D g2 = (Graphics2D) g.create();
				g2.setColor(INK_PRIMARY);
				g2.fillRect(0, 0, getWidth(), getHeight());
				g2.setColor(new Color(255, 255, 255, 14));
				for (int x = -getHeight(); x < getWidth(); x += 12) {
					g2.drawLine(x, getHeight(), x + getHeight(), 0);
				}
				g2.dispose();
			}
		};
		JLabel lblBannerBold = new JLabel("ICS26012 Assessment:");
		lblBannerBold.setFont(new Font("SansSerif", Font.BOLD, 12));
		lblBannerBold.setForeground(Color.WHITE);
		JLabel lblBannerSub = new JLabel("CPU Scheduling (SJF, PRIO) & Disk Management (SCAN, SSTF) Simulator");
		lblBannerSub.setFont(new Font("SansSerif", Font.PLAIN, 12));
		lblBannerSub.setForeground(new Color(209, 213, 219));
		announcementBar.add(lblBannerBold);
		announcementBar.add(lblBannerSub);
		root.add(announcementBar, BorderLayout.NORTH);

		// --- Main Body Container ---
		JPanel body = new JPanel(new BorderLayout(0, 18));
		body.setOpaque(false);
		body.setBorder(new EmptyBorder(16, 44, 24, 44));

		// --- Floating Pill Navigation Bar ---
		JPanel navBar = new JPanel(new BorderLayout());
		navBar.setOpaque(false);

		JPanel brandPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
		brandPanel.setOpaque(false);
		JLabel lblLogoIcon = new JLabel("❖");
		lblLogoIcon.setFont(new Font("SansSerif", Font.BOLD, 22));
		lblLogoIcon.setForeground(INK_PRIMARY);
		JLabel lblBrandName = new JLabel("schedOS");
		lblBrandName.setFont(new Font("SansSerif", Font.BOLD, 21));
		lblBrandName.setForeground(INK_PRIMARY);
		brandPanel.add(lblLogoIcon);
		brandPanel.add(lblBrandName);

		RoundedContainer pillNav = new RoundedContainer(22, BG_PILL, BORDER_HAIRLINE);
		pillNav.setLayout(new FlowLayout(FlowLayout.CENTER, 6, 4));
		pillNav.add(createNavLink("SJF", () -> cardLayout.show(mainContentPanel, "SJF")));
		pillNav.add(createNavLink("Priority", () -> cardLayout.show(mainContentPanel, "PRIO")));
		pillNav.add(createNavLink("SCAN", () -> cardLayout.show(mainContentPanel, "SCAN")));
		pillNav.add(createNavLink("SSTF", () -> cardLayout.show(mainContentPanel, "SSTF")));

		JPanel centerNavWrapper = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 2));
		centerNavWrapper.setOpaque(false);
		centerNavWrapper.add(pillNav);

		JPanel rightNavPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 2));
		rightNavPanel.setOpaque(false);

		PillButton btnNavAbout = new PillButton("About Group", BG_SURFACE, BG_PILL, INK_PRIMARY, 10, BORDER_HAIRLINE);
		btnNavAbout.setPreferredSize(new Dimension(118, 36));
		btnNavAbout.addActionListener(e -> cardLayout.show(mainContentPanel, "ABOUT"));

		PillButton btnNavExit = new PillButton("Exit ✕", INK_PRIMARY, INK_PRIMARY_HOVER, Color.WHITE, 10);
		btnNavExit.setPreferredSize(new Dimension(84, 36));
		btnNavExit.addActionListener(e -> System.exit(0));

		rightNavPanel.add(btnNavAbout);
		rightNavPanel.add(btnNavExit);

		navBar.add(brandPanel, BorderLayout.WEST);
		navBar.add(centerNavWrapper, BorderLayout.CENTER);
		navBar.add(rightNavPanel, BorderLayout.EAST);
		body.add(navBar, BorderLayout.NORTH);

		// --- Split Hero Section ---
		JPanel heroSplit = new JPanel(new GridBagLayout());
		heroSplit.setOpaque(false);
		GridBagConstraints hGbc = new GridBagConstraints();
		hGbc.fill = GridBagConstraints.BOTH;
		hGbc.gridy = 0;

		JPanel heroLeft = new JPanel();
		heroLeft.setLayout(new BoxLayout(heroLeft, BoxLayout.Y_AXIS));
		heroLeft.setOpaque(false);
		heroLeft.setBorder(new EmptyBorder(24, 8, 12, 16));

		JLabel lblEyebrow = new JLabel("OPERATING SYSTEMS SIMULATOR");
		lblEyebrow.setFont(new Font("SansSerif", Font.BOLD, 11));
		lblEyebrow.setForeground(INK_SECONDARY);
		lblEyebrow.setAlignmentX(Component.LEFT_ALIGNMENT);

		JLabel lblHeroTitle = new JLabel("<html><div style='line-height:1.12;'>"
				+ "Unified CPU & Disk<br>"
				+ "scheduling engine with<br>"
				+ "full execution telemetry."
				+ "</div></html>");
		lblHeroTitle.setFont(new Font("SansSerif", Font.PLAIN, 38));
		lblHeroTitle.setForeground(INK_PRIMARY);
		lblHeroTitle.setAlignmentX(Component.LEFT_ALIGNMENT);

		JLabel lblHeroDesc = new JLabel("<html><div style='line-height:1.5; width:450px;'>"
				+ "Interactive simulation suite for Non-Preemptive SJF, Preemptive Priority, "
				+ "bidirectional SCAN, and Shortest Seek Time First (SSTF) — complete with "
				+ "Gantt timelines, seek path graphs, and step-by-step metrics."
				+ "</div></html>");
		lblHeroDesc.setFont(new Font("SansSerif", Font.PLAIN, 14));
		lblHeroDesc.setForeground(INK_SECONDARY);
		lblHeroDesc.setAlignmentX(Component.LEFT_ALIGNMENT);

		heroLeft.add(lblEyebrow);
		heroLeft.add(Box.createVerticalStrut(14));
		heroLeft.add(lblHeroTitle);
		heroLeft.add(Box.createVerticalStrut(18));
		heroLeft.add(lblHeroDesc);
		heroLeft.add(Box.createVerticalStrut(32));
		heroLeft.add(Box.createVerticalStrut(6));


		hGbc.gridx = 0;
		hGbc.weightx = 0.54;
		heroSplit.add(heroLeft, hGbc);

		PlatterHeroArtwork artworkPanel = new PlatterHeroArtwork();
		hGbc.gridx = 1;
		hGbc.weightx = 0.46;
		heroSplit.add(artworkPanel, hGbc);

		body.add(heroSplit, BorderLayout.CENTER);

		// --- Bottom Section: 4 Equal Bento Cards ---
		JPanel bottomSection = new JPanel(new BorderLayout(0, 12));
		bottomSection.setOpaque(false);

		JLabel lblSectionHeading = new JLabel("Select a scheduling algorithm module", SwingConstants.CENTER);
		lblSectionHeading.setFont(new Font("SansSerif", Font.PLAIN, 20));
		lblSectionHeading.setForeground(INK_PRIMARY);
		bottomSection.add(lblSectionHeading, BorderLayout.NORTH);

		JPanel bentoGrid = new JPanel(new GridLayout(1, 4, 16, 0));
		bentoGrid.setOpaque(false);
		bentoGrid.setPreferredSize(new Dimension(0, 148));

		bentoGrid.add(createBentoModuleCard(
        		"CPU • MODULE",
        		"Shortest Job First",
        		"Non-preemptive burst queue • Hazmene Taguinod",
        		ACCENT_COBALT,
        		() -> cardLayout.show(mainContentPanel, "SJF")));

		bentoGrid.add(createBentoModuleCard(
				"CPU • MODULE",
				"Priority Scheduling",
				"Preemptive / non-preemptive queue • Hazmene Taguinod",
				ACCENT_COBALT,
				() -> cardLayout.show(mainContentPanel, "PRIO")));

		bentoGrid.add(createBentoModuleCard(
				"DISK • MODULE",
				"SCAN Algorithm",
				"Bidirectional elevator sweep • Andrea Virador",
				ACCENT_TEAL,
				() -> cardLayout.show(mainContentPanel, "SCAN")));

		bentoGrid.add(createBentoModuleCard(
        		"DISK • MODULE",
       			"SSTF Algorithm",
        		"Shortest seek time first • Jewel Chua",
        		ACCENT_TEAL,
        		() -> cardLayout.show(mainContentPanel, "SSTF")));

		bottomSection.add(bentoGrid, BorderLayout.CENTER);
		body.add(bottomSection, BorderLayout.SOUTH);

		root.add(body, BorderLayout.CENTER);
		return root;
	}

	private JButton createNavLink(String text, Runnable action) {
		JButton btn = new JButton(text);
		btn.setFont(new Font("SansSerif", Font.BOLD, 12));
		btn.setForeground(INK_PRIMARY);
		btn.setFocusPainted(false);
		btn.setBorderPainted(false);
		btn.setContentAreaFilled(false);
		btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
		btn.setBorder(new EmptyBorder(6, 14, 6, 14));
		btn.addMouseListener(new MouseAdapter() {
			@Override
			public void mouseEntered(MouseEvent e) {
				btn.setForeground(ACCENT_COBALT);
			}

			@Override
			public void mouseExited(MouseEvent e) {
				btn.setForeground(INK_PRIMARY);
			}
		});
		btn.addActionListener(e -> action.run());
		return btn;
	}

	private JPanel createBentoModuleCard(String badge, String title, String subtitle, Color badgeColor, Runnable onClick) {
		RoundedContainer card = new RoundedContainer(16, BG_SURFACE, BORDER_HAIRLINE);
		card.setLayout(new BorderLayout(0, 6));
		card.setBorder(new EmptyBorder(16, 18, 16, 18));
		card.setCursor(new Cursor(Cursor.HAND_CURSOR));

		JPanel topRow = new JPanel(new BorderLayout());
		topRow.setOpaque(false);

		JLabel lblBadge = new JLabel(badge);
		lblBadge.setFont(new Font("SansSerif", Font.BOLD, 10));
		lblBadge.setForeground(badgeColor);

		JLabel lblArrow = new JLabel("↗");
		lblArrow.setFont(new Font("SansSerif", Font.BOLD, 13));
		lblArrow.setForeground(INK_SECONDARY);

		topRow.add(lblBadge, BorderLayout.WEST);
		topRow.add(lblArrow, BorderLayout.EAST);

		JPanel textStack = new JPanel(new GridLayout(2, 1, 0, 4));
		textStack.setOpaque(false);

		JLabel lblTitle = new JLabel(title);
		lblTitle.setFont(new Font("SansSerif", Font.BOLD, 15));
		lblTitle.setForeground(INK_PRIMARY);

		JLabel lblSub = new JLabel("<html>" + subtitle + "</html>");
		lblSub.setFont(new Font("SansSerif", Font.PLAIN, 12));
		lblSub.setForeground(INK_SECONDARY);

		textStack.add(lblTitle);
		textStack.add(lblSub);

		card.add(topRow, BorderLayout.NORTH);
		card.add(textStack, BorderLayout.CENTER);

		card.addMouseListener(new MouseAdapter() {
			@Override
			public void mouseEntered(MouseEvent e) {
				card.setColors(new Color(241, 244, 249, 248), INK_PRIMARY);
				card.repaint();
			}

			@Override
			public void mouseExited(MouseEvent e) {
				card.setColors(BG_SURFACE, BORDER_HAIRLINE);
				card.repaint();
			}

			@Override
			public void mouseClicked(MouseEvent e) {
				onClick.run();
			}
		});

		return card;
	}

	// =========================================================
	// 2. FULL-SCREEN IN-APP "ABOUT SIMULATOR & TEAM" INTERFACE
	// =========================================================
	private JPanel createAboutPanel() {
		JPanel panel = new JPanel(new BorderLayout(20, 20));
		panel.setOpaque(false);
		panel.setBorder(new EmptyBorder(24, 44, 32, 44));

		JPanel topBar = new JPanel(new BorderLayout());
		topBar.setOpaque(false);

		PillButton btnBack = new PillButton("← Back to Overview", BG_SURFACE, BG_PILL, INK_PRIMARY, 10, BORDER_HAIRLINE);
		btnBack.setPreferredSize(new Dimension(174, 40));
		btnBack.addActionListener(e -> cardLayout.show(mainContentPanel, "MENU"));

		JPanel titleGroup = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 6));
		titleGroup.setOpaque(false);
		JLabel lblTitle = new JLabel("About the Simulator & Development Team");
		lblTitle.setFont(new Font("SansSerif", Font.BOLD, 22));
		lblTitle.setForeground(INK_PRIMARY);

		JLabel lblTag = new JLabel("  ICS26012 • OPERATING SYSTEMS  ");
		lblTag.setFont(new Font("SansSerif", Font.BOLD, 10));
		lblTag.setForeground(INK_PRIMARY);
		lblTag.setOpaque(true);
		lblTag.setBackground(ACCENT_PERIWINKLE);
		lblTag.setBorder(new EmptyBorder(4, 8, 4, 8));

		titleGroup.add(lblTitle);
		titleGroup.add(lblTag);

		topBar.add(btnBack, BorderLayout.WEST);
		topBar.add(titleGroup, BorderLayout.CENTER);
		JPanel rightSpacer = new JPanel();
		rightSpacer.setOpaque(false);
		rightSpacer.setPreferredSize(new Dimension(174, 40));
		topBar.add(rightSpacer, BorderLayout.EAST);

		panel.add(topBar, BorderLayout.NORTH);

		JPanel contentStack = new JPanel(new BorderLayout(0, 22));
		contentStack.setOpaque(false);

		RoundedContainer overviewCard = new RoundedContainer(20, BG_SURFACE, BORDER_HAIRLINE);
		overviewCard.setLayout(new BorderLayout(0, 12));
		overviewCard.setBorder(new EmptyBorder(28, 34, 28, 34));

		JPanel overviewHeader = new JPanel(new BorderLayout());
		overviewHeader.setOpaque(false);

		JLabel lblOverviewEyebrow = new JLabel("PROJECT OVERVIEW & ARCHITECTURAL VISION");
		lblOverviewEyebrow.setFont(new Font("SansSerif", Font.BOLD, 11));
		lblOverviewEyebrow.setForeground(ACCENT_COBALT);

		JLabel lblCourseBadge = new JLabel("CPU & Disk Scheduling Suite");
		lblCourseBadge.setFont(new Font("SansSerif", Font.BOLD, 12));
		lblCourseBadge.setForeground(INK_TERTIARY);

		overviewHeader.add(lblOverviewEyebrow, BorderLayout.WEST);
		overviewHeader.add(lblCourseBadge, BorderLayout.EAST);

		JTextArea txtOverviewParagraph = new JTextArea(
				"The CPU and Disk Scheduling Simulator (schedOS) is an interactive educational platform developed for "
				+ "ICS26012 (Operating Systems) to demonstrate how core resource allocation algorithms manage process execution "
				+ "and storage I/O requests. By separating pure algorithmic computation from a unified graphical interface, "
				+ "the simulator allows users to test custom workloads, inspect step-by-step seek sequences and scheduling "
				+ "timelines, and evaluate performance metrics such as total head movement, average seek distance, waiting time, "
				+ "and turnaround efficiency across both CPU and disk subsystems.\n\n");
		txtOverviewParagraph.setEditable(false);
		txtOverviewParagraph.setLineWrap(true);
		txtOverviewParagraph.setWrapStyleWord(true);
		txtOverviewParagraph.setOpaque(false);
		txtOverviewParagraph.setFont(new Font("SansSerif", Font.PLAIN, 15));
		txtOverviewParagraph.setForeground(INK_SECONDARY);
		txtOverviewParagraph.setBorder(new EmptyBorder(4, 0, 0, 0));

		overviewCard.add(overviewHeader, BorderLayout.NORTH);
		overviewCard.add(txtOverviewParagraph, BorderLayout.CENTER);

		contentStack.add(overviewCard, BorderLayout.NORTH);

		JPanel teamWrapper = new JPanel(new BorderLayout(0, 12));
		teamWrapper.setOpaque(false);

		JLabel lblTeamHeading = new JLabel("Members & Assigned Modules");
		lblTeamHeading.setFont(new Font("SansSerif", Font.BOLD, 17));
		lblTeamHeading.setForeground(INK_PRIMARY);
		lblTeamHeading.setBorder(new EmptyBorder(0, 4, 0, 0));
		teamWrapper.add(lblTeamHeading, BorderLayout.NORTH);

		JPanel membersGrid = new JPanel(new GridLayout(2, 2, 18, 18));
		membersGrid.setOpaque(false);

		membersGrid.add(createMemberDetailCard(
				"01 • CPU SCHEDULING",
				"Hazmene Andrea Taguinod",
				"Shortest Job First (SJF — Non-Preemptive)",
				"Implements non-preemptive burst-time ordering, process arrival handling, and waiting/turnaround time computation.",
				ACCENT_COBALT));

		membersGrid.add(createMemberDetailCard(
				"02 • CPU SCHEDULING",
				"Hazmene Andrea Taguinod",
				"Priority Scheduling (Preemptive)",
				"Implements preemptive priority-based context switching, dynamic ready-queue evaluation, and execution timeline metrics.",
				ACCENT_COBALT));

		membersGrid.add(createMemberDetailCard(
				"03 • DISK MANAGEMENT",
				"Andrea Venice R. Virador",
				"SCAN (Elevator Disk Scheduling)",
				"Implements bidirectional cylinder traversal (0 to N-1), boundary sweep logic, duplicate request handling, and seek telemetry.",
				ACCENT_TEAL));

		membersGrid.add(createMemberDetailCard(
				"04 • DISK MANAGEMENT",
				"Jewel Jose T. Chua",
				"Shortest Seek Time First (SSTF)",
				"Implements minimum-distance cylinder selection from the current read/write head position and total seek distance tracking.",
				ACCENT_TEAL));

		teamWrapper.add(membersGrid, BorderLayout.CENTER);
		contentStack.add(teamWrapper, BorderLayout.CENTER);

		panel.add(contentStack, BorderLayout.CENTER);
		return panel;
	}

	private JPanel createMemberDetailCard(String roleBadge, String memberName, String moduleTitle, String description, Color accent) {
		RoundedContainer card = new RoundedContainer(18, BG_SURFACE, BORDER_HAIRLINE);
		card.setLayout(new BorderLayout(0, 8));
		card.setBorder(new EmptyBorder(20, 24, 20, 24));

		JPanel header = new JPanel(new GridLayout(2, 1, 0, 4));
		header.setOpaque(false);

		JLabel lblRole = new JLabel(roleBadge);
		lblRole.setFont(new Font("SansSerif", Font.BOLD, 10));
		lblRole.setForeground(accent);

		JLabel lblName = new JLabel(memberName);
		lblName.setFont(new Font("SansSerif", Font.BOLD, 18));
		lblName.setForeground(INK_PRIMARY);

		header.add(lblRole);
		header.add(lblName);

		JPanel details = new JPanel(new BorderLayout(0, 6));
		details.setOpaque(false);

		JLabel lblModule = new JLabel(moduleTitle);
		lblModule.setFont(new Font("SansSerif", Font.BOLD, 13));
		lblModule.setForeground(INK_PRIMARY);

		JLabel lblDesc = new JLabel("<html><div style='line-height:1.4;'>" + description + "</div></html>");
		lblDesc.setFont(new Font("SansSerif", Font.PLAIN, 12));
		lblDesc.setForeground(INK_SECONDARY);

		details.add(lblModule, BorderLayout.NORTH);
		details.add(lblDesc, BorderLayout.CENTER);

		card.add(header, BorderLayout.NORTH);
		card.add(details, BorderLayout.CENTER);

		return card;
	}

	// =========================================================
	// 3. SCAN DISK SCHEDULING WORKSPACE (WITH disk.png BELOW RESET)
	// =========================================================
		private JPanel createSjfPanel() {
		JPanel panel = new JPanel(new BorderLayout(18, 18));
		panel.setOpaque(false);
		panel.setBorder(new EmptyBorder(20, 28, 22, 28));

		JPanel topBar = new JPanel(new BorderLayout());
		topBar.setOpaque(false);

		PillButton btnBack = new PillButton("← Back to Overview", BG_SURFACE, BG_PILL, INK_PRIMARY, 10, BORDER_HAIRLINE);
		btnBack.setPreferredSize(new Dimension(174, 38));
		btnBack.addActionListener(e -> cardLayout.show(mainContentPanel, "MENU"));

		JPanel centerTitle = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 4));
		centerTitle.setOpaque(false);
		JLabel lblHeader = new JLabel("Shortest Job First (SJF)");
		lblHeader.setFont(new Font("SansSerif", Font.BOLD, 21));
		lblHeader.setForeground(INK_PRIMARY);

		JLabel lblChip = new JLabel("  CPU SCHEDULING • NON-PREEMPTIVE  ");
		lblChip.setFont(new Font("SansSerif", Font.BOLD, 10));
		lblChip.setForeground(INK_PRIMARY);
		lblChip.setOpaque(true);
		lblChip.setBackground(ACCENT_PERIWINKLE);
		lblChip.setBorder(new EmptyBorder(4, 8, 4, 8));

		centerTitle.add(lblHeader);
		centerTitle.add(lblChip);

		PillButton btnTopSample = new PillButton("Load Sample", ACCENT_PERIWINKLE, ACCENT_PERIWINKLE_HOVER, INK_PRIMARY, 10);
		btnTopSample.setPreferredSize(new Dimension(135, 38));
		btnTopSample.addActionListener(e -> loadSjfSampleData());

		topBar.add(btnBack, BorderLayout.WEST);
		topBar.add(centerTitle, BorderLayout.CENTER);
		topBar.add(btnTopSample, BorderLayout.EAST);
		panel.add(topBar, BorderLayout.NORTH);

		// Left Input Card
		RoundedContainer inputCard = new RoundedContainer(18, BG_SURFACE, BORDER_HAIRLINE);
		inputCard.setLayout(new BorderLayout(0, 12));
		inputCard.setPreferredSize(new Dimension(340, 0));
		inputCard.setBorder(new EmptyBorder(20, 22, 16, 22));

		JPanel formPanel = new JPanel(new GridBagLayout());
		formPanel.setOpaque(false);
		GridBagConstraints gbc = new GridBagConstraints();
		gbc.fill = GridBagConstraints.HORIZONTAL;
		gbc.weightx = 1.0;
		gbc.gridx = 0;

		JLabel lblFormTitle = new JLabel("Process Parameters");
		lblFormTitle.setFont(new Font("SansSerif", Font.BOLD, 17));
		lblFormTitle.setForeground(INK_PRIMARY);
		gbc.gridy = 0;
		gbc.insets = new Insets(0, 0, 12, 0);
		formPanel.add(lblFormTitle, gbc);

		gbc.gridy = 1;
		gbc.insets = new Insets(2, 0, 4, 0);
		formPanel.add(createFieldLabel("Process IDs"), gbc);
		gbc.gridy = 2;
		gbc.insets = new Insets(0, 0, 10, 0);
		txtSjfPids = createStyledTextField("P1, P2, P3, P4");
		formPanel.add(txtSjfPids, gbc);

		gbc.gridy = 3;
		gbc.insets = new Insets(2, 0, 4, 0);
		formPanel.add(createFieldLabel("Arrival Times"), gbc);
		gbc.gridy = 4;
		gbc.insets = new Insets(0, 0, 10, 0);
		txtSjfArrivals = createStyledTextField("");
		formPanel.add(txtSjfArrivals, gbc);

		gbc.gridy = 5;
		gbc.insets = new Insets(2, 0, 4, 0);
		formPanel.add(createFieldLabel("Burst Times"), gbc);
		gbc.gridy = 6;
		gbc.insets = new Insets(0, 0, 14, 0);
		txtSjfBursts = createStyledTextField("");
		formPanel.add(txtSjfBursts, gbc);

		PillButton btnCompute = new PillButton("Compute SJF", INK_PRIMARY, INK_PRIMARY_HOVER, Color.WHITE, 10);
		btnCompute.setPreferredSize(new Dimension(0, 42));
		btnCompute.addActionListener(e -> runSjfSimulation());

		PillButton btnClear = new PillButton("Reset / Clear", BG_SURFACE, BG_PILL, INK_SECONDARY, 10, BORDER_HAIRLINE);
		btnClear.setPreferredSize(new Dimension(0, 36));
		btnClear.addActionListener(e -> clearSjfFields());

		gbc.gridy = 7;
		gbc.insets = new Insets(2, 0, 8, 0);
		formPanel.add(btnCompute, gbc);

		gbc.gridy = 8;
		gbc.insets = new Insets(0, 0, 0, 0);
		formPanel.add(btnClear, gbc);

		inputCard.add(formPanel, BorderLayout.NORTH);
		panel.add(inputCard, BorderLayout.WEST);

		// Right Output Area
		JPanel rightArea = new JPanel(new BorderLayout(0, 14));
		rightArea.setOpaque(false);

		JPanel kpiRow = new JPanel(new GridLayout(1, 3, 14, 0));
		kpiRow.setOpaque(false);

		lblKpiAvgWait = new JLabel("—");
		lblKpiAvgTat = new JLabel("—");
		lblKpiTotalTime = new JLabel("—");

		kpiRow.add(createKpiCard("AVG WAITING TIME", lblKpiAvgWait, INK_PRIMARY));
		kpiRow.add(createKpiCard("AVG TURNAROUND TIME", lblKpiAvgTat, ACCENT_COBALT));
		kpiRow.add(createKpiCard("TOTAL CPU TIME", lblKpiTotalTime, ACCENT_TEAL));

		rightArea.add(kpiRow, BorderLayout.NORTH);

		JPanel visualsGrid = new JPanel(new GridLayout(2, 1, 0, 14));
		visualsGrid.setOpaque(false);

		RoundedContainer ganttCard = new RoundedContainer(18, BG_SURFACE, BORDER_HAIRLINE);
		ganttCard.setLayout(new BorderLayout(0, 4));
		ganttCard.setBorder(new EmptyBorder(14, 18, 14, 18));

		JLabel lblGanttTitle = new JLabel("GANTT CHART TIMELINE");
		lblGanttTitle.setFont(new Font("SansSerif", Font.BOLD, 10));
		lblGanttTitle.setForeground(INK_TERTIARY);
		ganttCard.add(lblGanttTitle, BorderLayout.NORTH);

		sjfGanttPanel = new SjfGanttPanel();
		ganttCard.add(sjfGanttPanel, BorderLayout.CENTER);

		RoundedContainer logCard = new RoundedContainer(18, BG_SURFACE, BORDER_HAIRLINE);
		logCard.setLayout(new BorderLayout(0, 8));
		logCard.setBorder(new EmptyBorder(14, 18, 14, 18));

		JLabel lblLogTitle = new JLabel("EXECUTION ORDER & PROCESS METRICS");
		lblLogTitle.setFont(new Font("SansSerif", Font.BOLD, 10));
		lblLogTitle.setForeground(INK_TERTIARY);
		logCard.add(lblLogTitle, BorderLayout.NORTH);

		txtSjfOutput = new JTextArea();
		txtSjfOutput.setEditable(false);
		txtSjfOutput.setFont(new Font("Consolas", Font.PLAIN, 13));
		txtSjfOutput.setForeground(INK_PRIMARY);
		txtSjfOutput.setBackground(BG_CANVAS);
		txtSjfOutput.setBorder(new EmptyBorder(10, 12, 10, 12));

		JScrollPane scrollOutput = new JScrollPane(txtSjfOutput);
		scrollOutput.setBorder(BorderFactory.createLineBorder(BORDER_HAIRLINE));
		logCard.add(scrollOutput, BorderLayout.CENTER);

		visualsGrid.add(ganttCard);
		visualsGrid.add(logCard);
		rightArea.add(visualsGrid, BorderLayout.CENTER);

		panel.add(rightArea, BorderLayout.CENTER);
		return panel;
	}

	private void runSjfSimulation() {
		try {
			String atText = txtSjfArrivals.getText().trim();
			String btText = txtSjfBursts.getText().trim();

			if (atText.isEmpty() || btText.isEmpty()) {
				showError("Arrival Times and Burst Times cannot be empty.");
				return;
			}

			String[] atParts = atText.split("[,\\s]+");
			String[] btParts = btText.split("[,\\s]+");

			if (atParts.length != btParts.length) {
				showError("Arrival Times (" + atParts.length + ") and Burst Times (" + btParts.length + ") must have the same count.");
				return;
			}

			String pidText = txtSjfPids.getText().trim();
			String[] pidParts = pidText.isEmpty() ? new String[0] : pidText.split("[,\\s]+");

			List<Main_SJF.Process> input = new ArrayList<>();
			for (int i = 0; i < btParts.length; i++) {
				int at = Integer.parseInt(atParts[i]);
				int bt = Integer.parseInt(btParts[i]);
				if (at < 0) {
					showError("Arrival Time must be 0 or greater (found " + at + ").");
					return;
				}
				if (bt <= 0) {
					showError("Burst Time must be greater than 0 (found " + bt + ").");
					return;
				}
				String pid = (i < pidParts.length && !pidParts[i].isEmpty()) ? pidParts[i] : ("P" + (i + 1));
				input.add(new Main_SJF.Process(pid, at, bt));
			}

			Main_SJF sjf = new Main_SJF(input);
			sjf.computeSJF();

			lblKpiAvgWait.setText(String.format("%.2f u", sjf.getAvgWaitingTime()));
			lblKpiAvgTat.setText(String.format("%.2f u", sjf.getAvgTurnaroundTime()));
			lblKpiTotalTime.setText(sjf.getTotalTime() + " u");

			StringBuilder sb = new StringBuilder();
			sb.append("Execution Order:\n");
			List<Main_SJF.Process> order = sjf.getExecutionOrder();
			for (int i = 0; i < order.size(); i++) {
				if (i > 0) sb.append(" -> ");
				sb.append(order.get(i).pid);
			}
			sb.append("\n\nPID    AT    BT    ST    CT    TAT    WT    RT\n");
			sb.append("----------------------------------------------\n");
			for (Main_SJF.Process p : sjf.getProcesses()) {
				sb.append(String.format("%-6s %-5d %-5d %-5d %-5d %-6d %-5d %-5d%n",
						p.pid, p.arrivalTime, p.burstTime, p.startTime,
						p.completionTime, p.turnaroundTime, p.waitingTime, p.responseTime));
			}
			sb.append(String.format("%nAverage Waiting Time    = %.2f%n", sjf.getAvgWaitingTime()));
			sb.append(String.format("Average Turnaround Time = %.2f%n", sjf.getAvgTurnaroundTime()));
			sb.append(String.format("Average Response Time   = %.2f%n", sjf.getAvgResponseTime()));

			txtSjfOutput.setText(sb.toString());
			txtSjfOutput.setCaretPosition(0);

			sjfGanttPanel.setBlocks(sjf.getGanttChart(), sjf.getTotalTime());

		} catch (NumberFormatException ex) {
			showError("Invalid input detected. Please enter whole numbers for Arrival and Burst times.");
		}
	}

	private void loadSjfSampleData() {
		txtSjfPids.setText("P1, P2, P3, P4");
		txtSjfArrivals.setText(randomNumbers(4, 0, 10));
		txtSjfBursts.setText(randomNumbers(4, 1, 11));
	}

	private String randomNumbers(int count, int minInclusive, int maxExclusive) {
		StringBuilder values = new StringBuilder();
		for (int i = 0; i < count; i++) {
			if (i > 0) values.append(", ");
			values.append(ThreadLocalRandom.current().nextInt(minInclusive, maxExclusive));
		}
		return values.toString();
	}

	private String randomDiskRequests(int count, int diskSize) {
		List<Integer> cylinders = new ArrayList<>();
		for (int cylinder = 0; cylinder < diskSize; cylinder++) {
			cylinders.add(cylinder);
		}
		Collections.shuffle(cylinders, ThreadLocalRandom.current());

		StringBuilder requests = new StringBuilder();
		for (int i = 0; i < count; i++) {
			if (i > 0) requests.append(", ");
			requests.append(cylinders.get(i));
		}
		return requests.toString();
	}

	private void clearSjfFields() {
		txtSjfPids.setText("P1, P2, P3, P4");
		txtSjfArrivals.setText("");
		txtSjfBursts.setText("");
		txtSjfOutput.setText("");
		lblKpiAvgWait.setText("—");
		lblKpiAvgTat.setText("—");
		lblKpiTotalTime.setText("—");
		sjfGanttPanel.clearBlocks();
	}

	private class SjfGanttPanel extends JPanel {
		private List<Main_SJF.GanttBlock> blocks = new ArrayList<>();
		private int totalTime = 0;

		public SjfGanttPanel() {
			setOpaque(false);
		}

		public void setBlocks(List<Main_SJF.GanttBlock> blocks, int totalTime) {
			this.blocks = blocks;
			this.totalTime = totalTime;
			repaint();
		}

		public void clearBlocks() {
			this.blocks = new ArrayList<>();
			this.totalTime = 0;
			repaint();
		}

		@Override
		protected void paintComponent(Graphics g) {
			super.paintComponent(g);
			Graphics2D g2 = (Graphics2D) g.create();
			g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

			if (blocks == null || blocks.isEmpty() || totalTime <= 0) {
				g2.setColor(INK_TERTIARY);
				g2.setFont(new Font("SansSerif", Font.PLAIN, 13));
				String msg = "Enter Arrival & Burst times or click 'Load Sample' and 'Compute SJF' to draw the Gantt chart.";
				FontMetrics fm = g2.getFontMetrics();
				g2.drawString(msg, Math.max(20, (getWidth() - fm.stringWidth(msg)) / 2), getHeight() / 2);
				g2.dispose();
				return;
			}

			int padX = 24;
			int barY = Math.max(24, (getHeight() - 56) / 2);
			int barH = 42;
			int availW = Math.max(10, getWidth() - padX * 2);

			Color[] palette = {
				new Color(219, 234, 254),
				new Color(204, 251, 241),
				new Color(237, 233, 254),
				new Color(254, 243, 199)
			};

			int colorIdx = 0;
			g2.setFont(new Font("SansSerif", Font.BOLD, 12));
			for (Main_SJF.GanttBlock b : blocks) {
				int x1 = padX + (int) (((double) b.startTime / totalTime) * availW);
				int x2 = padX + (int) (((double) b.endTime / totalTime) * availW);
				int w = Math.max(2, x2 - x1);

				boolean isIdle = "IDLE".equals(b.pid);
				g2.setColor(isIdle ? BG_PILL : palette[colorIdx++ % palette.length]);
				g2.fill(new RoundRectangle2D.Float(x1, barY, w, barH, 8, 8));

				g2.setColor(isIdle ? INK_TERTIARY : INK_PRIMARY);
				g2.draw(new RoundRectangle2D.Float(x1, barY, w, barH, 8, 8));

				String label = b.pid + " (" + (b.endTime - b.startTime) + ")";
				FontMetrics fm = g2.getFontMetrics();
				if (fm.stringWidth(label) <= w - 6) {
					g2.drawString(label, x1 + (w - fm.stringWidth(label)) / 2, barY + barH / 2 + 4);
				} else if (fm.stringWidth(b.pid) <= w - 4) {
					g2.drawString(b.pid, x1 + (w - fm.stringWidth(b.pid)) / 2, barY + barH / 2 + 4);
				}

				g2.setFont(new Font("Consolas", Font.PLAIN, 11));
				g2.setColor(INK_SECONDARY);
				g2.drawString(String.valueOf(b.startTime), x1 - 4, barY + barH + 16);
				g2.setFont(new Font("SansSerif", Font.BOLD, 12));
			}

			g2.setFont(new Font("Consolas", Font.PLAIN, 11));
			g2.setColor(INK_SECONDARY);
			g2.drawString(String.valueOf(totalTime), padX + availW - 6, barY + barH + 16);

			g2.dispose();
		}
	}

			private JPanel createPrioPanel() {
		JPanel panel = new JPanel(new BorderLayout(18, 18));
		panel.setOpaque(false);
		panel.setBorder(new EmptyBorder(20, 28, 22, 28));

		JPanel topBar = new JPanel(new BorderLayout());
		topBar.setOpaque(false);

		PillButton btnBack = new PillButton("← Back to Overview", BG_SURFACE, BG_PILL, INK_PRIMARY, 10, BORDER_HAIRLINE);
		btnBack.setPreferredSize(new Dimension(174, 38));
		btnBack.addActionListener(e -> cardLayout.show(mainContentPanel, "MENU"));

		JPanel centerTitle = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 4));
		centerTitle.setOpaque(false);
		JLabel lblHeader = new JLabel("Priority Scheduling (PRIO)");
		lblHeader.setFont(new Font("SansSerif", Font.BOLD, 21));
		lblHeader.setForeground(INK_PRIMARY);

		JLabel lblChip = new JLabel("  CPU SCHEDULING • LOWER # = HIGHER PRIO  ");
		lblChip.setFont(new Font("SansSerif", Font.BOLD, 10));
		lblChip.setForeground(INK_PRIMARY);
		lblChip.setOpaque(true);
		lblChip.setBackground(ACCENT_PERIWINKLE);
		lblChip.setBorder(new EmptyBorder(4, 8, 4, 8));

		centerTitle.add(lblHeader);
		centerTitle.add(lblChip);

		PillButton btnTopSample = new PillButton("Load Sample", ACCENT_PERIWINKLE, ACCENT_PERIWINKLE_HOVER, INK_PRIMARY, 10);
		btnTopSample.setPreferredSize(new Dimension(135, 38));
		btnTopSample.addActionListener(e -> loadPrioSampleData());

		topBar.add(btnBack, BorderLayout.WEST);
		topBar.add(centerTitle, BorderLayout.CENTER);
		topBar.add(btnTopSample, BorderLayout.EAST);
		panel.add(topBar, BorderLayout.NORTH);

		// Left Input Card
		RoundedContainer inputCard = new RoundedContainer(18, BG_SURFACE, BORDER_HAIRLINE);
		inputCard.setLayout(new BorderLayout(0, 12));
		inputCard.setPreferredSize(new Dimension(340, 0));
		inputCard.setBorder(new EmptyBorder(20, 22, 16, 22));

		JPanel formPanel = new JPanel(new GridBagLayout());
		formPanel.setOpaque(false);
		GridBagConstraints gbc = new GridBagConstraints();
		gbc.fill = GridBagConstraints.HORIZONTAL;
		gbc.weightx = 1.0;
		gbc.gridx = 0;

		JLabel lblFormTitle = new JLabel("Process Parameters");
		lblFormTitle.setFont(new Font("SansSerif", Font.BOLD, 17));
		lblFormTitle.setForeground(INK_PRIMARY);
		gbc.gridy = 0;
		gbc.insets = new Insets(0, 0, 12, 0);
		formPanel.add(lblFormTitle, gbc);

		gbc.gridy = 1;
		gbc.insets = new Insets(2, 0, 4, 0);
		formPanel.add(createFieldLabel("Process IDs"), gbc);
		gbc.gridy = 2;
		gbc.insets = new Insets(0, 0, 10, 0);
		txtPrioPids = createStyledTextField("P1, P2, P3, P4");
		formPanel.add(txtPrioPids, gbc);

		gbc.gridy = 3;
		gbc.insets = new Insets(2, 0, 4, 0);
		formPanel.add(createFieldLabel("Arrival Times"), gbc);
		gbc.gridy = 4;
		gbc.insets = new Insets(0, 0, 10, 0);
		txtPrioArrivals = createStyledTextField("");
		formPanel.add(txtPrioArrivals, gbc);

		gbc.gridy = 5;
		gbc.insets = new Insets(2, 0, 4, 0);
		formPanel.add(createFieldLabel("Burst Times"), gbc);
		gbc.gridy = 6;
		gbc.insets = new Insets(0, 0, 10, 0);
		txtPrioBursts = createStyledTextField("");
		formPanel.add(txtPrioBursts, gbc);

		gbc.gridy = 7;
		gbc.insets = new Insets(2, 0, 4, 0);
		formPanel.add(createFieldLabel("Priority Values (lower = higher priority)"), gbc);
		gbc.gridy = 8;
		gbc.insets = new Insets(0, 0, 10, 0);
		txtPrioPriorities = createStyledTextField("");
		formPanel.add(txtPrioPriorities, gbc);

		chkPrioPreemptive = new JCheckBox("Preemptive Mode");
		chkPrioPreemptive.setFont(new Font("SansSerif", Font.BOLD, 13));
		chkPrioPreemptive.setForeground(INK_PRIMARY);
		chkPrioPreemptive.setOpaque(false);
		chkPrioPreemptive.setSelected(true);
		gbc.gridy = 9;
		gbc.insets = new Insets(0, 0, 12, 0);
		formPanel.add(chkPrioPreemptive, gbc);

		PillButton btnCompute = new PillButton("Compute Priority", INK_PRIMARY, INK_PRIMARY_HOVER, Color.WHITE, 10);
		btnCompute.setPreferredSize(new Dimension(0, 42));
		btnCompute.addActionListener(e -> runPrioSimulation());

		PillButton btnClear = new PillButton("Reset / Clear", BG_SURFACE, BG_PILL, INK_SECONDARY, 10, BORDER_HAIRLINE);
		btnClear.setPreferredSize(new Dimension(0, 36));
		btnClear.addActionListener(e -> clearPrioFields());

		gbc.gridy = 10;
		gbc.insets = new Insets(2, 0, 8, 0);
		formPanel.add(btnCompute, gbc);

		gbc.gridy = 11;
		gbc.insets = new Insets(0, 0, 0, 0);
		formPanel.add(btnClear, gbc);

		inputCard.add(formPanel, BorderLayout.NORTH);
		panel.add(inputCard, BorderLayout.WEST);

		// Right Output Area
		JPanel rightArea = new JPanel(new BorderLayout(0, 14));
		rightArea.setOpaque(false);

		JPanel kpiRow = new JPanel(new GridLayout(1, 3, 14, 0));
		kpiRow.setOpaque(false);

		lblPrioKpiAvgWait = new JLabel("—");
		lblPrioKpiAvgTat = new JLabel("—");
		lblPrioKpiTotalTime = new JLabel("—");

		kpiRow.add(createKpiCard("AVG WAITING TIME", lblPrioKpiAvgWait, INK_PRIMARY));
		kpiRow.add(createKpiCard("AVG TURNAROUND TIME", lblPrioKpiAvgTat, ACCENT_COBALT));
		kpiRow.add(createKpiCard("TOTAL CPU TIME", lblPrioKpiTotalTime, ACCENT_TEAL));

		rightArea.add(kpiRow, BorderLayout.NORTH);

		JPanel visualsGrid = new JPanel(new GridLayout(2, 1, 0, 14));
		visualsGrid.setOpaque(false);

		RoundedContainer ganttCard = new RoundedContainer(18, BG_SURFACE, BORDER_HAIRLINE);
		ganttCard.setLayout(new BorderLayout(0, 4));
		ganttCard.setBorder(new EmptyBorder(14, 18, 14, 18));

		JLabel lblGanttTitle = new JLabel("GANTT CHART TIMELINE (1 UNIT PER TICK)");
		lblGanttTitle.setFont(new Font("SansSerif", Font.BOLD, 10));
		lblGanttTitle.setForeground(INK_TERTIARY);
		ganttCard.add(lblGanttTitle, BorderLayout.NORTH);

		prioGanttPanel = new PrioGanttPanel();
		ganttCard.add(prioGanttPanel, BorderLayout.CENTER);

		RoundedContainer logCard = new RoundedContainer(18, BG_SURFACE, BORDER_HAIRLINE);
		logCard.setLayout(new BorderLayout(0, 8));
		logCard.setBorder(new EmptyBorder(14, 18, 14, 18));

		JLabel lblLogTitle = new JLabel("EXECUTION TIMELINE & PROCESS METRICS");
		lblLogTitle.setFont(new Font("SansSerif", Font.BOLD, 10));
		lblLogTitle.setForeground(INK_TERTIARY);
		logCard.add(lblLogTitle, BorderLayout.NORTH);

		txtPrioOutput = new JTextArea();
		txtPrioOutput.setEditable(false);
		txtPrioOutput.setFont(new Font("Consolas", Font.PLAIN, 13));
		txtPrioOutput.setForeground(INK_PRIMARY);
		txtPrioOutput.setBackground(BG_CANVAS);
		txtPrioOutput.setBorder(new EmptyBorder(10, 12, 10, 12));

		JScrollPane scrollOutput = new JScrollPane(txtPrioOutput);
		scrollOutput.setBorder(BorderFactory.createLineBorder(BORDER_HAIRLINE));
		logCard.add(scrollOutput, BorderLayout.CENTER);

		visualsGrid.add(ganttCard);
		visualsGrid.add(logCard);
		rightArea.add(visualsGrid, BorderLayout.CENTER);

		panel.add(rightArea, BorderLayout.CENTER);
		return panel;
	}

	private void runPrioSimulation() {
		try {
			String atText = txtPrioArrivals.getText().trim();
			String btText = txtPrioBursts.getText().trim();
			String prText = txtPrioPriorities.getText().trim();

			if (atText.isEmpty() || btText.isEmpty() || prText.isEmpty()) {
				showError("Arrival Times, Burst Times, and Priority values cannot be empty.");
				return;
			}

			String[] atParts = atText.split("[,\\s]+");
			String[] btParts = btText.split("[,\\s]+");
			String[] prParts = prText.split("[,\\s]+");

			if (atParts.length != btParts.length || btParts.length != prParts.length) {
				showError("Arrival Times (" + atParts.length + "), Burst Times (" + btParts.length
						+ "), and Priorities (" + prParts.length + ") must have the same count.");
				return;
			}

			String pidText = txtPrioPids.getText().trim();
			String[] pidParts = pidText.isEmpty() ? new String[0] : pidText.split("[,\\s]+");

			List<Main_PRIO.ProcessItem> input = new ArrayList<>();
			for (int i = 0; i < btParts.length; i++) {
				int at = Integer.parseInt(atParts[i]);
				int bt = Integer.parseInt(btParts[i]);
				int pr = Integer.parseInt(prParts[i]);
				if (at < 0) {
					showError("Arrival Time must be 0 or greater (found " + at + ").");
					return;
				}
				if (bt <= 0) {
					showError("Burst Time must be greater than 0 (found " + bt + ").");
					return;
				}
				String pid = (i < pidParts.length && !pidParts[i].isEmpty()) ? pidParts[i] : ("P" + (i + 1));
				input.add(new Main_PRIO.ProcessItem(pid, at, bt, pr));
			}

			boolean preemptive = chkPrioPreemptive.isSelected();
			Main_PRIO.ScheduleResult result = Main_PRIO.runPriorityScheduling(input, preemptive);

			double totalWait = 0;
			double totalTat = 0;
			double totalRt = 0;
			int maxCt = 0;
			for (Main_PRIO.ProcessItem p : result.processes) {
				totalWait += p.waitingTime;
				totalTat += p.turnaroundTime;
				totalRt += p.responseTime;
				if (p.completionTime > maxCt) {
					maxCt = p.completionTime;
				}
			}
			int count = result.processes.size();
			double avgWait = count > 0 ? totalWait / count : 0;
			double avgTat = count > 0 ? totalTat / count : 0;
			double avgRt = count > 0 ? totalRt / count : 0;
			lblPrioKpiAvgWait.setText(String.format("%.2f u", avgWait));
			lblPrioKpiAvgTat.setText(String.format("%.2f u", avgTat));
			lblPrioKpiAvgRt.setText(String.format("%.2f u", avgRt));
			lblPrioKpiTotalTime.setText(maxCt + " u");

			StringBuilder sb = new StringBuilder();
			sb.append("Mode: ").append(preemptive ? "Preemptive" : "Non-Preemptive").append("\n");
			sb.append("Tick Timeline:\n");
			for (int i = 0; i < result.ganttOrder.size(); i++) {
				if (i > 0) sb.append(" -> ");
				sb.append(result.ganttOrder.get(i));
			}
			sb.append("\n\nPID    AT    BT    PRIO  ST    CT    TAT   WT    RT\n");
			sb.append("----------------------------------------------\n");
			for (Main_PRIO.ProcessItem p : result.processes) {
				sb.append(String.format("%-6s %-5d %-5d %-5d %-5d %-5d %-5d %-5d %-5d%n",
						p.pid, p.arrivalTime, p.burstTime, p.priority,
						p.startTime, p.completionTime, p.turnaroundTime, p.waitingTime, p.responseTime));
			}
			sb.append(String.format("%nAverage Waiting Time    = %.2f%n", avgWait));
			sb.append(String.format("Average Turnaround Time = %.2f%n", avgTat));
			sb.append(String.format("Average Response Time   = %.2f%n", avgRt));
			txtPrioOutput.setText(sb.toString());
			txtPrioOutput.setCaretPosition(0);

			prioGanttPanel.setTimeline(result.ganttOrder);

		} catch (NumberFormatException ex) {
			showError("Invalid input detected. Please enter whole numbers for Arrival, Burst, and Priority.");
		}
	}

	private void loadPrioSampleData() {
		txtPrioPids.setText("P1, P2, P3, P4");
		txtPrioArrivals.setText(randomNumbers(4, 0, 10));
		txtPrioBursts.setText(randomNumbers(4, 1, 11));
		txtPrioPriorities.setText(randomNumbers(4, 1, 6));
	}

	private void clearPrioFields() {
		txtPrioPids.setText("P1, P2, P3, P4");
		txtPrioArrivals.setText("");
		txtPrioBursts.setText("");
		txtPrioPriorities.setText("");
		chkPrioPreemptive.setSelected(true);
		txtPrioOutput.setText("");
		lblPrioKpiAvgWait.setText("—");
		lblPrioKpiAvgTat.setText("—");
		lblPrioKpiTotalTime.setText("—");
		prioGanttPanel.clearTimeline();
	}

	private class PrioGanttPanel extends JPanel {
		private List<String> ticks = new ArrayList<>();

		public PrioGanttPanel() {
			setOpaque(false);
		}

		public void setTimeline(List<String> ticks) {
			this.ticks = ticks != null ? ticks : new ArrayList<>();
			repaint();
		}

		public void clearTimeline() {
			this.ticks = new ArrayList<>();
			repaint();
		}

		@Override
		protected void paintComponent(Graphics g) {
			super.paintComponent(g);
			Graphics2D g2 = (Graphics2D) g.create();
			g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

			if (ticks.isEmpty()) {
				g2.setColor(INK_TERTIARY);
				g2.setFont(new Font("SansSerif", Font.PLAIN, 13));
				String msg = "Enter Arrival, Burst, and Priority values (or click 'Load Sample') to draw the Gantt chart.";
				FontMetrics fm = g2.getFontMetrics();
				g2.drawString(msg, Math.max(20, (getWidth() - fm.stringWidth(msg)) / 2), getHeight() / 2);
				g2.dispose();
				return;
			}

			int totalUnits = ticks.size();
			int padX = 24;
			int barY = Math.max(24, (getHeight() - 56) / 2);
			int barH = 42;
			int availW = Math.max(10, getWidth() - padX * 2);

			Color[] palette = {
				new Color(219, 234, 254),
				new Color(204, 251, 241),
				new Color(237, 233, 254),
				new Color(254, 243, 199)
			};

			// Merge adjacent identical PID ticks into blocks
			int start = 0;
			int colorIdx = 0;
			g2.setFont(new Font("SansSerif", Font.BOLD, 12));
			while (start < totalUnits) {
				String pid = ticks.get(start);
				int end = start + 1;
				while (end < totalUnits && ticks.get(end).equals(pid)) {
					end++;
				}

				int x1 = padX + (int) (((double) start / totalUnits) * availW);
				int x2 = padX + (int) (((double) end / totalUnits) * availW);
				int w = Math.max(2, x2 - x1);

				boolean isIdle = "IDLE".equals(pid);
				g2.setColor(isIdle ? new Color(229, 231, 235) : palette[colorIdx++ % palette.length]);
				g2.fill(new RoundRectangle2D.Float(x1, barY, w, barH, 8, 8));

				g2.setColor(isIdle ? INK_TERTIARY : INK_PRIMARY);
				g2.draw(new RoundRectangle2D.Float(x1, barY, w, barH, 8, 8));

				String label = pid + " (" + (end - start) + ")";
				FontMetrics fm = g2.getFontMetrics();
				if (fm.stringWidth(label) <= w - 6) {
					g2.drawString(label, x1 + (w - fm.stringWidth(label)) / 2, barY + barH / 2 + 4);
				} else if (fm.stringWidth(pid) <= w - 4) {
					g2.drawString(pid, x1 + (w - fm.stringWidth(pid)) / 2, barY + barH / 2 + 4);
				}

				g2.setFont(new Font("Consolas", Font.PLAIN, 11));
				g2.setColor(INK_SECONDARY);
				g2.drawString(String.valueOf(start), x1 - 4, barY + barH + 16);
				g2.setFont(new Font("SansSerif", Font.BOLD, 12));

				start = end;
			}

			g2.setFont(new Font("Consolas", Font.PLAIN, 11));
			g2.setColor(INK_SECONDARY);
			g2.drawString(String.valueOf(totalUnits), padX + availW - 6, barY + barH + 16);

			g2.dispose();
		}
	}

		private JPanel createSSTFPanel() {
		JPanel panel = new JPanel(new BorderLayout(18, 18));
		panel.setOpaque(false);
		panel.setBorder(new EmptyBorder(20, 28, 22, 28));

		JPanel topBar = new JPanel(new BorderLayout());
		topBar.setOpaque(false);

		PillButton btnBack = new PillButton("← Back to Overview", BG_SURFACE, BG_PILL, INK_PRIMARY, 10, BORDER_HAIRLINE);
		btnBack.setPreferredSize(new Dimension(174, 38));
		btnBack.addActionListener(e -> cardLayout.show(mainContentPanel, "MENU"));

		JPanel centerTitle = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 4));
		centerTitle.setOpaque(false);
		JLabel lblHeader = new JLabel("SSTF Disk Scheduling");
		lblHeader.setFont(new Font("SansSerif", Font.BOLD, 21));
		lblHeader.setForeground(INK_PRIMARY);

		JLabel lblChip = new JLabel("  SHORTEST SEEK TIME FIRST • 0 TO N-1  ");
		lblChip.setFont(new Font("SansSerif", Font.BOLD, 10));
		lblChip.setForeground(INK_PRIMARY);
		lblChip.setOpaque(true);
		lblChip.setBackground(ACCENT_PERIWINKLE);
		lblChip.setBorder(new EmptyBorder(4, 8, 4, 8));

		centerTitle.add(lblHeader);
		centerTitle.add(lblChip);

		PillButton btnTopSample = new PillButton("Load Sample", ACCENT_PERIWINKLE, ACCENT_PERIWINKLE_HOVER, INK_PRIMARY, 10);
		btnTopSample.setPreferredSize(new Dimension(135, 38));
		btnTopSample.addActionListener(e -> loadSstfSampleData());

		topBar.add(btnBack, BorderLayout.WEST);
		topBar.add(centerTitle, BorderLayout.CENTER);
		topBar.add(btnTopSample, BorderLayout.EAST);
		panel.add(topBar, BorderLayout.NORTH);

		RoundedContainer inputCard = new RoundedContainer(18, BG_SURFACE, BORDER_HAIRLINE);
		inputCard.setLayout(new BorderLayout(0, 12));
		inputCard.setPreferredSize(new Dimension(340, 0));
		inputCard.setBorder(new EmptyBorder(20, 22, 16, 22));

		JPanel formPanel = new JPanel(new GridBagLayout());
		formPanel.setOpaque(false);
		GridBagConstraints gbc = new GridBagConstraints();
		gbc.fill = GridBagConstraints.HORIZONTAL;
		gbc.weightx = 1.0;
		gbc.gridx = 0;

		JLabel lblFormTitle = new JLabel("Simulation Parameters");
		lblFormTitle.setFont(new Font("SansSerif", Font.BOLD, 17));
		lblFormTitle.setForeground(INK_PRIMARY);
		gbc.gridy = 0;
		gbc.insets = new Insets(0, 0, 12, 0);
		formPanel.add(lblFormTitle, gbc);

		gbc.gridy = 1;
		gbc.insets = new Insets(2, 0, 4, 0);
		formPanel.add(createFieldLabel("Disk Size (default 200)"), gbc);
		gbc.gridy = 2;
		gbc.insets = new Insets(0, 0, 10, 0);
		txtSstfDiskSize = createStyledTextField("200");
		formPanel.add(txtSstfDiskSize, gbc);

		gbc.gridy = 3;
		gbc.insets = new Insets(2, 0, 4, 0);
		formPanel.add(createFieldLabel("Initial Head Position (0 to N-1)"), gbc);
		gbc.gridy = 4;
		gbc.insets = new Insets(0, 0, 10, 0);
		txtSstfInitialHead = createStyledTextField("");
		formPanel.add(txtSstfInitialHead, gbc);

		gbc.gridy = 5;
		gbc.insets = new Insets(2, 0, 4, 0);
		formPanel.add(createFieldLabel("Request Queue (comma or space separated)"), gbc);
		gbc.gridy = 6;
		gbc.insets = new Insets(0, 0, 14, 0);
		txtSstfRequests = createStyledTextField("");
		formPanel.add(txtSstfRequests, gbc);

		PillButton btnCompute = new PillButton("Compute SSTF", INK_PRIMARY, INK_PRIMARY_HOVER, Color.WHITE, 10);
		btnCompute.setPreferredSize(new Dimension(0, 42));
		btnCompute.addActionListener(e -> runSstfSimulation());

		PillButton btnClear = new PillButton("Reset / Clear", BG_SURFACE, BG_PILL, INK_SECONDARY, 10, BORDER_HAIRLINE);
		btnClear.setPreferredSize(new Dimension(0, 36));
		btnClear.addActionListener(e -> clearSstfFields());

		gbc.gridy = 7;
		gbc.insets = new Insets(2, 0, 8, 0);
		formPanel.add(btnCompute, gbc);

		gbc.gridy = 8;
		gbc.insets = new Insets(0, 0, 0, 0);
		formPanel.add(btnClear, gbc);

		inputCard.add(formPanel, BorderLayout.NORTH);
		panel.add(inputCard, BorderLayout.WEST);

		JPanel rightArea = new JPanel(new BorderLayout(0, 14));
		rightArea.setOpaque(false);

		JPanel kpiRow = new JPanel(new GridLayout(1, 3, 14, 0));
		kpiRow.setOpaque(false);

		lblSstfKpiTotalMovement = new JLabel("—");
		lblSstfKpiAvgSeek = new JLabel("—");
		lblSstfKpiTotalStops = new JLabel("—");

		kpiRow.add(createKpiCard("TOTAL HEAD MOVEMENT", lblSstfKpiTotalMovement, INK_PRIMARY));
		kpiRow.add(createKpiCard("AVERAGE SEEK DISTANCE", lblSstfKpiAvgSeek, ACCENT_COBALT));
		kpiRow.add(createKpiCard("TOTAL PATH STOPS", lblSstfKpiTotalStops, ACCENT_TEAL));

		rightArea.add(kpiRow, BorderLayout.NORTH);

		JPanel visualsGrid = new JPanel(new GridLayout(2, 1, 0, 14));
		visualsGrid.setOpaque(false);

		RoundedContainer graphCard = new RoundedContainer(18, BG_SURFACE, BORDER_HAIRLINE);
		graphCard.setLayout(new BorderLayout(0, 4));
		graphCard.setBorder(new EmptyBorder(14, 18, 14, 18));

		JLabel lblGraphTitle = new JLabel("HEAD MOVEMENT PATH VISUALIZATION");
		lblGraphTitle.setFont(new Font("SansSerif", Font.BOLD, 10));
		lblGraphTitle.setForeground(INK_TERTIARY);
		graphCard.add(lblGraphTitle, BorderLayout.NORTH);

		sstfGraphPanel = new HeadGraphPanel();
		graphCard.add(sstfGraphPanel, BorderLayout.CENTER);

		RoundedContainer logCard = new RoundedContainer(18, BG_SURFACE, BORDER_HAIRLINE);
		logCard.setLayout(new BorderLayout(0, 8));
		logCard.setBorder(new EmptyBorder(14, 18, 14, 18));

		JLabel lblLogTitle = new JLabel("SEEK SEQUENCE & STEP COMPUTATIONS");
		lblLogTitle.setFont(new Font("SansSerif", Font.BOLD, 10));
		lblLogTitle.setForeground(INK_TERTIARY);
		logCard.add(lblLogTitle, BorderLayout.NORTH);

		txtSstfOutput = new JTextArea();
		txtSstfOutput.setEditable(false);
		txtSstfOutput.setFont(new Font("Consolas", Font.PLAIN, 13));
		txtSstfOutput.setForeground(INK_PRIMARY);
		txtSstfOutput.setBackground(BG_CANVAS);
		txtSstfOutput.setBorder(new EmptyBorder(10, 12, 10, 12));

		JScrollPane scrollOutput = new JScrollPane(txtSstfOutput);
		scrollOutput.setBorder(BorderFactory.createLineBorder(BORDER_HAIRLINE));
		logCard.add(scrollOutput, BorderLayout.CENTER);

		visualsGrid.add(graphCard);
		visualsGrid.add(logCard);
		rightArea.add(visualsGrid, BorderLayout.CENTER);

		panel.add(rightArea, BorderLayout.CENTER);
		return panel;
	}

	private void runSstfSimulation() {
		try {
			String diskText = txtSstfDiskSize.getText().trim();
			int diskSize = 200;
			if (!diskText.isEmpty()) {
				diskSize = Integer.parseInt(diskText);
				if (diskSize <= 1) {
					showError("Disk Size must be greater than 1.");
					return;
				}
			} else {
				txtSstfDiskSize.setText("200");
			}

			String headText = txtSstfInitialHead.getText().trim();
			if (headText.isEmpty()) {
				showError("Initial Head Position cannot be empty.");
				return;
			}
			int initialHead = Integer.parseInt(headText);
			if (initialHead < 0 || initialHead >= diskSize) {
				showError("Initial Head Position must be between 0 and " + (diskSize - 1) + ".");
				return;
			}

			String reqText = txtSstfRequests.getText().trim();
			if (reqText.isEmpty()) {
				showError("Request Queue cannot be empty.");
				return;
			}

			String[] parts = reqText.split("[,\\s]+");
			int[] requests = new int[parts.length];
			for (int i = 0; i < parts.length; i++) {
				int val = Integer.parseInt(parts[i]);
				if (val < 0 || val >= diskSize) {
					showError("Request '" + val + "' is out of range (0 to " + (diskSize - 1) + ").");
					return;
				}
				requests[i] = val;
			}

			Main_SSTF.SSTFResult res = Main_SSTF.computeSSTF(initialHead, requests, requests.length);

			lblSstfKpiTotalMovement.setText(res.totalHeadMovement + " cyl");
			lblSstfKpiAvgSeek.setText(String.format("%.2f cyl", res.averageSeekDistance));
			lblSstfKpiTotalStops.setText(res.sequenceCount + " stops");

			StringBuilder sb = new StringBuilder();
			sb.append("Initial Head Position: ").append(initialHead).append("\n");
			sb.append("Seek path:\n").append(initialHead);
			for (int i = 0; i < res.sequenceCount; i++) {
				sb.append(" -> ").append(res.seekSequence[i]);
			}
			sb.append("\n\nHead Movement per Step:\n");
			int prev = initialHead;
			for (int i = 0; i < res.sequenceCount; i++) {
				sb.append(String.format("%d -> %d = %d\n", prev, res.seekSequence[i], res.stepMovements[i]));
				prev = res.seekSequence[i];
			}
			sb.append("\nTotal head movement: ").append(res.totalHeadMovement).append("\n");
			sb.append(String.format("Average seek distance: %.2f\n", res.averageSeekDistance));

			txtSstfOutput.setText(sb.toString());
			txtSstfOutput.setCaretPosition(0);

			sstfGraphPanel.setGraphData(diskSize, initialHead, res.seekSequence, res.sequenceCount);
		} catch (NumberFormatException ex) {
			showError("Invalid input detected. Please enter whole numbers only.");
		}
	}

	private void loadSstfSampleData() {
		txtSstfDiskSize.setText("200");
		txtSstfInitialHead.setText(String.valueOf(ThreadLocalRandom.current().nextInt(200)));
		txtSstfRequests.setText(randomDiskRequests(8, 200));
	}

	private void clearSstfFields() {
		txtSstfDiskSize.setText("200");
		txtSstfInitialHead.setText("");
		txtSstfRequests.setText("");
		txtSstfOutput.setText("");
		lblSstfKpiTotalMovement.setText("—");
		lblSstfKpiAvgSeek.setText("—");
		lblSstfKpiTotalStops.setText("—");
		sstfGraphPanel.clearGraph();
	}
	
	private JPanel createScanPanel() {
		JPanel panel = new JPanel(new BorderLayout(18, 18));
		panel.setOpaque(false);
		panel.setBorder(new EmptyBorder(20, 28, 22, 28));

		JPanel topBar = new JPanel(new BorderLayout());
		topBar.setOpaque(false);

		PillButton btnBack = new PillButton("← Back to Overview", BG_SURFACE, BG_PILL, INK_PRIMARY, 10, BORDER_HAIRLINE);
		btnBack.setPreferredSize(new Dimension(174, 38));
		btnBack.addActionListener(e -> cardLayout.show(mainContentPanel, "MENU"));

		JPanel centerTitle = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 4));
		centerTitle.setOpaque(false);
		JLabel lblHeader = new JLabel("SCAN Disk Scheduling");
		lblHeader.setFont(new Font("SansSerif", Font.BOLD, 21));
		lblHeader.setForeground(INK_PRIMARY);

		JLabel lblChip = new JLabel("  ELEVATOR ALGORITHM • 0 TO N-1  ");
		lblChip.setFont(new Font("SansSerif", Font.BOLD, 10));
		lblChip.setForeground(INK_PRIMARY);
		lblChip.setOpaque(true);
		lblChip.setBackground(ACCENT_PERIWINKLE);
		lblChip.setBorder(new EmptyBorder(4, 8, 4, 8));

		centerTitle.add(lblHeader);
		centerTitle.add(lblChip);

		PillButton btnTopSample = new PillButton("Load Sample (20)", ACCENT_PERIWINKLE, ACCENT_PERIWINKLE_HOVER, INK_PRIMARY, 10);
		btnTopSample.setPreferredSize(new Dimension(145, 38));
		btnTopSample.addActionListener(e -> loadScanSampleData());

		topBar.add(btnBack, BorderLayout.WEST);
		topBar.add(centerTitle, BorderLayout.CENTER);
		topBar.add(btnTopSample, BorderLayout.EAST);
		panel.add(topBar, BorderLayout.NORTH);

		// Left Input Card (Form on top + disk.png diagram right below Reset/Clear)
		RoundedContainer inputCard = new RoundedContainer(18, BG_SURFACE, BORDER_HAIRLINE);
		inputCard.setLayout(new BorderLayout(0, 12));
		inputCard.setPreferredSize(new Dimension(340, 0));
		inputCard.setBorder(new EmptyBorder(20, 22, 16, 22));

		JPanel formPanel = new JPanel(new GridBagLayout());
		formPanel.setOpaque(false);
		GridBagConstraints gbc = new GridBagConstraints();
		gbc.fill = GridBagConstraints.HORIZONTAL;
		gbc.weightx = 1.0;
		gbc.gridx = 0;

		JLabel lblFormTitle = new JLabel("Simulation Parameters");
		lblFormTitle.setFont(new Font("SansSerif", Font.BOLD, 17));
		lblFormTitle.setForeground(INK_PRIMARY);
		gbc.gridy = 0;
		gbc.insets = new Insets(0, 0, 12, 0);
		formPanel.add(lblFormTitle, gbc);

		gbc.gridy = 1;
		gbc.insets = new Insets(2, 0, 4, 0);
		formPanel.add(createFieldLabel("Disk Size (default 200)"), gbc);
		gbc.gridy = 2;
		gbc.insets = new Insets(0, 0, 10, 0);
		txtDiskSize = createStyledTextField("200");
		formPanel.add(txtDiskSize, gbc);

		gbc.gridy = 3;
		gbc.insets = new Insets(2, 0, 4, 0);
		formPanel.add(createFieldLabel("Initial Head Position (0 to N-1)"), gbc);
		gbc.gridy = 4;
		gbc.insets = new Insets(0, 0, 10, 0);
		txtInitialHead = createStyledTextField("");
		formPanel.add(txtInitialHead, gbc);

		gbc.gridy = 5;
		gbc.insets = new Insets(2, 0, 4, 0);
		formPanel.add(createFieldLabel("Initial Sweep Direction"), gbc);
		gbc.gridy = 6;
		gbc.insets = new Insets(0, 0, 10, 0);
		cmbDirection = new JComboBox<>(new String[]{"Right", "Left"});
		cmbDirection.setFont(new Font("SansSerif", Font.PLAIN, 13));
		cmbDirection.setBackground(BG_CANVAS);
		cmbDirection.setPreferredSize(new Dimension(0, 38));
		formPanel.add(cmbDirection, gbc);

		gbc.gridy = 7;
		gbc.insets = new Insets(2, 0, 4, 0);
		formPanel.add(createFieldLabel("Request Queue (comma or space separated)"), gbc);
		gbc.gridy = 8;
		gbc.insets = new Insets(0, 0, 14, 0);
		txtRequests = createStyledTextField("");
		txtRequests.setToolTipText("Supports 20+ cylinder requests separated by commas or spaces");
		formPanel.add(txtRequests, gbc);

		PillButton btnCompute = new PillButton("Compute SCAN", INK_PRIMARY, INK_PRIMARY_HOVER, Color.WHITE, 10);
		btnCompute.setPreferredSize(new Dimension(0, 42));
		btnCompute.addActionListener(e -> runScanSimulation());

		PillButton btnClear = new PillButton("Reset / Clear", BG_SURFACE, BG_PILL, INK_SECONDARY, 10, BORDER_HAIRLINE);
		btnClear.setPreferredSize(new Dimension(0, 36));
		btnClear.addActionListener(e -> clearScanFields());

		gbc.gridy = 9;
		gbc.insets = new Insets(2, 0, 8, 0);
		formPanel.add(btnCompute, gbc);

		gbc.gridy = 10;
		gbc.insets = new Insets(0, 0, 0, 0);
		formPanel.add(btnClear, gbc);

		inputCard.add(formPanel, BorderLayout.NORTH);

		// disk.png Diagram Section directly below Reset / Clear
		JPanel diagramWrapper = new JPanel(new BorderLayout(0, 6));
		diagramWrapper.setOpaque(false);
		diagramWrapper.setBorder(BorderFactory.createCompoundBorder(
				BorderFactory.createMatteBorder(1, 0, 0, 0, BORDER_HAIRLINE),
				new EmptyBorder(10, 0, 0, 0)));

		JLabel lblDiagramCaption = new JLabel("DISK PLATTER & CYLINDER GEOMETRY");
		lblDiagramCaption.setFont(new Font("SansSerif", Font.BOLD, 10));
		lblDiagramCaption.setForeground(INK_TERTIARY);
		diagramWrapper.add(lblDiagramCaption, BorderLayout.NORTH);

		DiskDiagramPanel diagramPanel = new DiskDiagramPanel();
		diagramWrapper.add(diagramPanel, BorderLayout.CENTER);

		inputCard.add(diagramWrapper, BorderLayout.CENTER);
		panel.add(inputCard, BorderLayout.WEST);

		// Right Output Area
		JPanel rightArea = new JPanel(new BorderLayout(0, 14));
		rightArea.setOpaque(false);

		JPanel kpiRow = new JPanel(new GridLayout(1, 3, 14, 0));
		kpiRow.setOpaque(false);

		lblKpiTotalMovement = new JLabel("—");
		lblKpiAvgSeek = new JLabel("—");
		lblKpiTotalStops = new JLabel("—");

		kpiRow.add(createKpiCard("TOTAL HEAD MOVEMENT", lblKpiTotalMovement, INK_PRIMARY));
		kpiRow.add(createKpiCard("AVERAGE SEEK DISTANCE", lblKpiAvgSeek, ACCENT_COBALT));
		kpiRow.add(createKpiCard("TOTAL PATH STOPS", lblKpiTotalStops, ACCENT_TEAL));

		rightArea.add(kpiRow, BorderLayout.NORTH);

		JPanel visualsGrid = new JPanel(new GridLayout(2, 1, 0, 14));
		visualsGrid.setOpaque(false);

		RoundedContainer graphCard = new RoundedContainer(18, BG_SURFACE, BORDER_HAIRLINE);
		graphCard.setLayout(new BorderLayout(0, 4));
		graphCard.setBorder(new EmptyBorder(14, 18, 14, 18));

		JLabel lblGraphTitle = new JLabel("HEAD MOVEMENT PATH VISUALIZATION");
		lblGraphTitle.setFont(new Font("SansSerif", Font.BOLD, 10));
		lblGraphTitle.setForeground(INK_TERTIARY);
		graphCard.add(lblGraphTitle, BorderLayout.NORTH);

		graphPanel = new HeadGraphPanel();
		graphCard.add(graphPanel, BorderLayout.CENTER);

		RoundedContainer logCard = new RoundedContainer(18, BG_SURFACE, BORDER_HAIRLINE);
		logCard.setLayout(new BorderLayout(0, 8));
		logCard.setBorder(new EmptyBorder(14, 18, 14, 18));

		JLabel lblLogTitle = new JLabel("SEEK SEQUENCE & STEP COMPUTATIONS");
		lblLogTitle.setFont(new Font("SansSerif", Font.BOLD, 10));
		lblLogTitle.setForeground(INK_TERTIARY);
		logCard.add(lblLogTitle, BorderLayout.NORTH);

		txtScanOutput = new JTextArea();
		txtScanOutput.setEditable(false);
		txtScanOutput.setFont(new Font("Consolas", Font.PLAIN, 13));
		txtScanOutput.setForeground(INK_PRIMARY);
		txtScanOutput.setBackground(BG_CANVAS);
		txtScanOutput.setBorder(new EmptyBorder(10, 12, 10, 12));

		JScrollPane scrollOutput = new JScrollPane(txtScanOutput);
		scrollOutput.setBorder(BorderFactory.createLineBorder(BORDER_HAIRLINE));
		logCard.add(scrollOutput, BorderLayout.CENTER);

		visualsGrid.add(graphCard);
		visualsGrid.add(logCard);
		rightArea.add(visualsGrid, BorderLayout.CENTER);

		panel.add(rightArea, BorderLayout.CENTER);

		return panel;
	}

	private JPanel createKpiCard(String label, JLabel valueLabel, Color accentColor) {
		RoundedContainer card = new RoundedContainer(16, BG_SURFACE, BORDER_HAIRLINE);
		card.setLayout(new GridLayout(2, 1, 0, 4));
		card.setBorder(new EmptyBorder(14, 18, 14, 18));

		JLabel lblTitle = new JLabel(label);
		lblTitle.setFont(new Font("SansSerif", Font.BOLD, 10));
		lblTitle.setForeground(INK_TERTIARY);

		valueLabel.setFont(new Font("SansSerif", Font.BOLD, 22));
		valueLabel.setForeground(accentColor);

		card.add(lblTitle);
		card.add(valueLabel);
		return card;
	}

	private JLabel createFieldLabel(String text) {
		JLabel lbl = new JLabel(text);
		lbl.setFont(new Font("SansSerif", Font.BOLD, 12));
		lbl.setForeground(INK_PRIMARY);
		return lbl;
	}

	private JTextField createStyledTextField(String defaultText) {
		JTextField field = new JTextField(defaultText);
		field.setFont(new Font("SansSerif", Font.PLAIN, 13));
		field.setForeground(INK_PRIMARY);
		field.setBackground(BG_CANVAS);
		field.setPreferredSize(new Dimension(0, 38));
		field.setBorder(BorderFactory.createCompoundBorder(
				BorderFactory.createLineBorder(BORDER_HAIRLINE, 1, true),
				new EmptyBorder(6, 12, 6, 12)));
		return field;
	}

	// =========================================================
	// 4. SCAN VALIDATION, EXECUTION & SAMPLE DATA
	// =========================================================
	private void runScanSimulation() {
		try {
			String diskText = txtDiskSize.getText().trim();
			int diskSize = 200;
			if (!diskText.isEmpty()) {
				diskSize = Integer.parseInt(diskText);
				if (diskSize <= 1) {
					showError("Disk Size must be greater than 1.");
					return;
				}
			} else {
				txtDiskSize.setText("200");
			}

			String headText = txtInitialHead.getText().trim();
			if (headText.isEmpty()) {
				showError("Initial Head Position cannot be empty.");
				return;
			}
			int initialHead = Integer.parseInt(headText);
			if (initialHead < 0 || initialHead >= diskSize) {
				showError("Initial Head Position must be between 0 and " + (diskSize - 1) + ".");
				return;
			}

			String reqText = txtRequests.getText().trim();
			if (reqText.isEmpty()) {
				showError("Request Queue cannot be empty.");
				return;
			}

			String[] parts = reqText.split("[,\\s]+");
			if (parts.length > 100) {
				showError("Maximum of 100 requests allowed.");
				return;
			}

			int[] requests = new int[100];
			int requestCount = 0;

			for (String part : parts) {
				int val = Integer.parseInt(part);
				if (val < 0 || val >= diskSize) {
					showError("Request '" + val + "' is out of range (0 to " + (diskSize - 1) + ").");
					return;
				}
				requests[requestCount] = val;
				requestCount++;
			}

			String direction = (String) cmbDirection.getSelectedItem();

			Main_SCAN scan = new Main_SCAN(diskSize, initialHead, direction, requests, requestCount);
			scan.computeSCAN();

			int[] seq = scan.getSeekSequence();
			int[] steps = scan.getStepMovements();
			int seqCount = scan.getSequenceCount();

			lblKpiTotalMovement.setText(scan.getTotalHeadMovement() + " cyl");
			lblKpiAvgSeek.setText(String.format("%.2f cyl", scan.getAverageSeekDistance()));
			lblKpiTotalStops.setText(seqCount + " stops");

			StringBuilder sb = new StringBuilder();
			sb.append("Initial Head Position: ").append(initialHead)
			  .append("   |   Initial Direction: ").append(direction).append("\n");
			sb.append("Order of Service (Seek Sequence):\n").append(initialHead);
			for (int i = 0; i < seqCount; i++) {
				sb.append(" -> ").append(seq[i]);
			}
			sb.append("\n\nHead Movement per Step:\n");
			int prev = initialHead;
			for (int i = 0; i < seqCount; i++) {
				sb.append(String.format("Step %-2d: |%3d - %3d| = %d\n", (i + 1), seq[i], prev, steps[i]));
				prev = seq[i];
			}
			sb.append("\nTotal Head Movement = ").append(scan.getTotalHeadMovement()).append("\n");
			sb.append(String.format("Average Seek Distance = %d / %d = %.2f\n",
					scan.getTotalHeadMovement(), requestCount, scan.getAverageSeekDistance()));

			txtScanOutput.setText(sb.toString());
			txtScanOutput.setCaretPosition(0);

			graphPanel.setGraphData(diskSize, initialHead, seq, seqCount);

		} catch (NumberFormatException ex) {
			showError("Invalid input detected. Please enter whole numbers only.");
		}
	}

	private void loadScanSampleData() {
		txtDiskSize.setText("200");
		txtInitialHead.setText(String.valueOf(ThreadLocalRandom.current().nextInt(200)));
		cmbDirection.setSelectedItem(ThreadLocalRandom.current().nextBoolean() ? "Left" : "Right");
		txtRequests.setText(randomDiskRequests(20, 200));
	}

	private void clearScanFields() {
		txtDiskSize.setText("200");
		txtInitialHead.setText("");
		cmbDirection.setSelectedIndex(0);
		txtRequests.setText("");
		txtScanOutput.setText("");
		lblKpiTotalMovement.setText("—");
		lblKpiAvgSeek.setText("—");
		lblKpiTotalStops.setText("—");
		graphPanel.clearGraph();
	}

	private void showError(String message) {
		JOptionPane.showMessageDialog(this, message, "Input Validation Error", JOptionPane.ERROR_MESSAGE);
	}

	private JPanel createPlaceholderPanel() {
		JPanel p = new JPanel(new BorderLayout(16, 16));
		p.setOpaque(false);
		p.setBorder(new EmptyBorder(20, 28, 22, 28));

		PillButton btnBack = new PillButton("← Back to Overview", BG_SURFACE, BG_PILL, INK_PRIMARY, 10, BORDER_HAIRLINE);
		btnBack.setPreferredSize(new Dimension(174, 38));
		btnBack.addActionListener(e -> cardLayout.show(mainContentPanel, "MENU"));

		JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
		top.setOpaque(false);
		top.add(btnBack);

		RoundedContainer card = new RoundedContainer(18, BG_SURFACE, BORDER_HAIRLINE);
		card.setLayout(new GridBagLayout());
		JLabel lbl = new JLabel("Teammate's Module Screen — Connect Main_SJF, Main_PRIO, or Main_SSTF here.");
		lbl.setFont(new Font("SansSerif", Font.BOLD, 16));
		lbl.setForeground(INK_SECONDARY);
		card.add(lbl);

		p.add(top, BorderLayout.NORTH);
		p.add(card, BorderLayout.CENTER);
		return p;
	}

	// =========================================================
	// 5. PROCEDURAL SCHEDULER RING ARTWORK + UNIFIED 4-MODULE BADGE
	// =========================================================
	private class PlatterHeroArtwork extends JPanel {
		public PlatterHeroArtwork() {
			setOpaque(false);
			setPreferredSize(new Dimension(420, 340));
		}

		@Override
		protected void paintComponent(Graphics g) {
			super.paintComponent(g);
			Graphics2D g2 = (Graphics2D) g.create();
			g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

			int cx = getWidth() / 2 - 15;
			int cy = getHeight() / 2;
			int torusRadius = Math.min(getWidth(), getHeight()) / 3;
			int discCount = 26;

			for (int i = 0; i < discCount; i++) {
				double angle = (2 * Math.PI * i) / discCount - 0.5;
				int dx = cx + (int) (Math.cos(angle) * torusRadius);
				int dy = cy + (int) (Math.sin(angle) * (torusRadius * 0.85));

				AffineTransform old = g2.getTransform();
				g2.translate(dx, dy);
				g2.rotate(angle + Math.PI / 3);

				int w = 78;
				int h = 36;

				GradientPaint gp = new GradientPaint(
						-w / 2f, -h / 2f, new Color(248, 250, 252),
						w / 2f, h / 2f, new Color(148, 163, 184));
				g2.setPaint(gp);
				g2.fill(new Ellipse2D.Double(-w / 2.0, -h / 2.0, w, h));

				g2.setColor(new Color(255, 255, 255, 210));
				g2.setStroke(new BasicStroke(1.3f));
				g2.draw(new Ellipse2D.Double(-w / 2.0, -h / 2.0, w, h));

				g2.setColor(new Color(100, 116, 139, 90));
				g2.draw(new Ellipse2D.Double(-w / 2.0 + 2, -h / 2.0 + 2, w - 4, h - 4));

				g2.setTransform(old);
			}

			int cardW = 162;
			int cardH = 162;
			int cardX = getWidth() - cardW - 10;
			int cardY = getHeight() - cardH - 12;

			g2.setColor(new Color(15, 23, 42, 16));
			g2.fill(new RoundRectangle2D.Float(cardX + 3, cardY + 5, cardW, cardH, 16, 16));

			g2.setColor(Color.WHITE);
			g2.fill(new RoundRectangle2D.Float(cardX, cardY, cardW, cardH, 16, 16));
			g2.setColor(BORDER_HAIRLINE);
			g2.draw(new RoundRectangle2D.Float(cardX, cardY, cardW, cardH, 16, 16));

			g2.setColor(ACCENT_PERIWINKLE);
			g2.fill(new RoundRectangle2D.Float(cardX + cardW - 36, cardY + 12, 24, 24, 6, 6));
			g2.setColor(INK_PRIMARY);
			g2.setFont(new Font("SansSerif", Font.BOLD, 12));
			g2.drawString("❖", cardX + cardW - 30, cardY + 28);

			g2.setColor(new Color(71, 107, 178));
			g2.setFont(new Font("SansSerif", Font.PLAIN, 14));
			g2.drawString("schedOS", cardX + 16, cardY + 34);

			g2.setFont(new Font("SansSerif", Font.PLAIN, 46));
			g2.drawString("4", cardX + 16, cardY + 86);

			g2.setColor(INK_PRIMARY);
			g2.setFont(new Font("SansSerif", Font.BOLD, 12));
			g2.drawString("Core Algorithms", cardX + 16, cardY + 118);
			g2.setColor(INK_SECONDARY);
			g2.setFont(new Font("SansSerif", Font.PLAIN, 11));
			g2.drawString("2 CPU • 2 Disk Modules", cardX + 16, cardY + 136);

			g2.dispose();
		}
	}

	// =========================================================
	// 6. CUSTOM ROUNDED CONTAINERS & PILL BUTTONS
	// =========================================================
	private static class RoundedContainer extends JPanel {
		private final int radius;
		private Color fill;
		private Color stroke;

		public RoundedContainer(int radius, Color fill, Color stroke) {
			this.radius = radius;
			this.fill = fill;
			this.stroke = stroke;
			setOpaque(false);
		}

		public void setColors(Color fill, Color stroke) {
			this.fill = fill;
			this.stroke = stroke;
		}

		@Override
		protected void paintComponent(Graphics g) {
			Graphics2D g2 = (Graphics2D) g.create();
			g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
			g2.setColor(fill);
			g2.fill(new RoundRectangle2D.Float(0, 0, getWidth() - 1, getHeight() - 1, radius, radius));
			g2.setColor(stroke);
			g2.draw(new RoundRectangle2D.Float(0, 0, getWidth() - 1, getHeight() - 1, radius, radius));
			g2.dispose();
			super.paintComponent(g);
		}
	}

	private static class PillButton extends JButton {
		private final Color baseColor;
		private final Color hoverColor;
		private final Color borderColor;
		private final int radius;
		private Color currentColor;

		public PillButton(String text, Color baseColor, Color hoverColor, Color fgColor, int radius) {
			this(text, baseColor, hoverColor, fgColor, radius, null);
		}

		public PillButton(String text, Color baseColor, Color hoverColor, Color fgColor, int radius, Color borderColor) {
			super(text);
			this.baseColor = baseColor;
			this.hoverColor = hoverColor;
			this.borderColor = borderColor;
			this.radius = radius;
			this.currentColor = baseColor;

			setForeground(fgColor);
			setFont(new Font("SansSerif", Font.BOLD, 13));
			setFocusPainted(false);
			setBorderPainted(false);
			setContentAreaFilled(false);
			setCursor(new Cursor(Cursor.HAND_CURSOR));

			addMouseListener(new MouseAdapter() {
				@Override
				public void mouseEntered(MouseEvent e) {
					currentColor = hoverColor;
					repaint();
				}

				@Override
				public void mouseExited(MouseEvent e) {
					currentColor = baseColor;
					repaint();
				}
			});
		}

		@Override
		protected void paintComponent(Graphics g) {
			Graphics2D g2 = (Graphics2D) g.create();
			g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
			g2.setColor(currentColor);
			g2.fill(new RoundRectangle2D.Float(0, 0, getWidth() - 1, getHeight() - 1, radius, radius));
			if (borderColor != null) {
				g2.setColor(borderColor);
				g2.draw(new RoundRectangle2D.Float(0, 0, getWidth() - 1, getHeight() - 1, radius, radius));
			}
			g2.dispose();
			super.paintComponent(g);
		}
	}

	// =========================================================
	// 7. CLEAN SWISS-STYLED HEAD MOVEMENT GRAPH
	// =========================================================
	private class HeadGraphPanel extends JPanel {
		private int diskSize = 200;
		private int initialHead = -1;
		private int[] sequence;
		private int count = 0;

		public HeadGraphPanel() {
			setOpaque(false);
		}

		public void setGraphData(int diskSize, int initialHead, int[] sequence, int count) {
			this.diskSize = diskSize;
			this.initialHead = initialHead;
			this.sequence = sequence;
			this.count = count;
			repaint();
		}

		public void clearGraph() {
			this.initialHead = -1;
			this.count = 0;
			repaint();
		}

		@Override
		protected void paintComponent(Graphics g) {
			super.paintComponent(g);
			Graphics2D g2 = (Graphics2D) g.create();
			g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

			if (initialHead == -1 || count == 0) {
				g2.setColor(INK_TERTIARY);
				g2.setFont(new Font("SansSerif", Font.PLAIN, 13));
				String msg = "Enter parameters or click 'Load Sample (20)' and 'Compute SCAN' to draw the head path.";
				FontMetrics fm = g2.getFontMetrics();
				g2.drawString(msg, Math.max(20, (getWidth() - fm.stringWidth(msg)) / 2), getHeight() / 2);
				g2.dispose();
				return;
			}

			int leftMargin = 36;
			int rightMargin = 42;
			int topMargin = 32;
			int bottomMargin = 18;

			int width = getWidth() - leftMargin - rightMargin;
			int height = getHeight() - topMargin - bottomMargin;
			if (width <= 0 || height <= 0) {
				g2.dispose();
				return;
			}

			g2.setFont(new Font("SansSerif", Font.PLAIN, 10));
			for (int gIdx = 0; gIdx <= 4; gIdx++) {
				int gx = leftMargin + (width * gIdx) / 4;
				int cylLabel = ((diskSize - 1) * gIdx) / 4;
				g2.setColor(new Color(238, 240, 244));
				g2.drawLine(gx, topMargin, gx, topMargin + height);
				g2.setColor(INK_SECONDARY);
				g2.drawString(String.valueOf(cylLabel), gx - 8, topMargin - 10);
			}

			g2.setColor(BORDER_HAIRLINE);
			g2.drawLine(leftMargin, topMargin, leftMargin + width, topMargin);

			int totalPoints = count + 1;
			int[] allPoints = new int[totalPoints];
			allPoints[0] = initialHead;
			System.arraycopy(sequence, 0, allPoints, 1, count);

			double yStep = (double) height / Math.max(1, totalPoints - 1);

			int prevX = leftMargin + (int) (((double) allPoints[0] / (diskSize - 1)) * width);
			int prevY = topMargin;

			g2.setColor(INK_PRIMARY);
			g2.setStroke(new BasicStroke(2.0f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

			int tempPrevX = prevX;
			int tempPrevY = prevY;
			for (int i = 1; i < totalPoints; i++) {
				int curX = leftMargin + (int) (((double) allPoints[i] / (diskSize - 1)) * width);
				int curY = topMargin + (int) (i * yStep);
				g2.drawLine(tempPrevX, tempPrevY, curX, curY);
				tempPrevX = curX;
				tempPrevY = curY;
			}

			g2.setColor(ACCENT_COBALT);
			g2.fillOval(prevX - 5, prevY - 5, 10, 10);
			g2.setColor(INK_PRIMARY);
			g2.setFont(new Font("SansSerif", Font.BOLD, 11));
			g2.drawString(String.valueOf(allPoints[0]), prevX + 8, prevY + 4);

			for (int i = 1; i < totalPoints; i++) {
				int curX = leftMargin + (int) (((double) allPoints[i] / (diskSize - 1)) * width);
				int curY = topMargin + (int) (i * yStep);

				g2.setColor(ACCENT_TEAL);
				g2.fillOval(curX - 4, curY - 4, 8, 8);

				g2.setColor(INK_SECONDARY);
				g2.setFont(new Font("SansSerif", Font.PLAIN, 10));
				g2.drawString(String.valueOf(allPoints[i]), curX + 7, curY + 4);
			}

			g2.dispose();
		}
	}

	public static void main(String[] args) {
		SwingUtilities.invokeLater(() -> new gui().setVisible(true));
	}
}