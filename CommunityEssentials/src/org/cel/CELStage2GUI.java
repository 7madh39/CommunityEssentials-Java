package org.cel;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;

public class CELStage2GUI extends JFrame {

	private RegistryService registryService = new RegistryService();
	private InventoryService inventoryService = new InventoryService();
	private IssuanceService issuanceService = new IssuanceService();
	private PriorityPolicy priorityPolicy = new PriorityPolicy();
	private QuotaPolicy quotaPolicy = new QuotaPolicy();

	private DefaultTableModel inventoryModel = new DefaultTableModel(
			new Object[] { "ItemId", "Name", "Category", "QtyOnHand" }, 0);

	private DefaultTableModel issuanceModel = new DefaultTableModel(
			new Object[] { "IssuanceId", "HouseholdId", "Date", "Category", "Qty" }, 0);

	private static int issuanceCounter = 1;//عداد الصرف

	private CardLayout appCards;//تنقل بين شاشات
	private JPanel appCenter;//شاشة البداية
	private JTabbedPane tabs;//التطبيق الرئيسي

	private JLabel statusLabel = new JLabel("Ready");//أسفل الشاشة: يعرض رسائل مثل: Success 

	private DefaultListModel<String> lowStockListModel = new DefaultListModel<>();//عرض المواد اللي كميتها قليلة
	private JList<String> lowStockList = new JList<>(lowStockListModel);//عرض المواد اللي كميتها قليلة

	private JTextField reportFilterHouseholdId = new JTextField();

	private final Color LIGHT_BG = new Color(244, 246, 248);//ألوان الواجهة
	private final Color LIGHT_PANEL = Color.WHITE;
	private final Color LIGHT_TEXT = new Color(30, 30, 30);
	private final Color LIGHT_MUTED = new Color(110, 110, 110);

	private final Color PRIMARY = new Color(47, 111, 216);
	private final Color SUCCESS = new Color(76, 175, 80);
	private final Color WARNING = new Color(245, 166, 35);
	private final Color DANGER = new Color(231, 76, 60);

	public static void main(String[] args) {
		SwingUtilities.invokeLater(() -> new CELStage2GUI().setVisible(true));//لما تجهز خيط الواجهة الرسومية، افتح نافذة CELStage2GUI واعرضها
	}

	public CELStage2GUI() {
		setTitle("Community Essentials Lite (CEL) - Stage 2 GUI");
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setSize(1050, 700);
		setLocationRelativeTo(null);//يفتح النافذة بنص الشاشة

		JPanel headerBar = new JPanel(new BorderLayout());
		headerBar.setBorder(new EmptyBorder(12, 12, 8, 12));//النص ما يكون لازق بالحواف

		JLabel header = new JLabel("COMMUNITY ESSENTIALS LITE (CEL) — Stage 2 (GUI + Exceptions)");
		header.setFont(new Font("Segoe UI", Font.BOLD, 16));
		headerBar.add(header, BorderLayout.WEST);//فالعنوان طالع على اليسار من الشريط

		add(headerBar, BorderLayout.NORTH);

		inventoryService.addItem(new Item("I001", "Blanket", "Blanket", 0));//بيانات مبدئية للمخزون عشان ما يكون فاضي المخزون
		inventoryService.addItem(new Item("I002", "Hygiene Kit", "Hygiene Kit", 0));
		inventoryService.addItem(new Item("I003", "Heater", "Heater", 0));
		inventoryService.addItem(new Item("I004", "Baby Supply", "Baby Supply", 0));

		tabs = new JTabbedPane();//التبويبات الي عندي وهمي 6
		tabs.addTab("1) Register", registerPanel());//كل Tab = دالة تبني Panel خاص
		tabs.addTab("2) Donation", donationPanel());
		tabs.addTab("3) Inventory", inventoryPanel());
		tabs.addTab("4) Priority", priorityPanel());
		tabs.addTab("5) Issuance", issuancePanelWizard());
		tabs.addTab("6) Reports", reportsPanel());

		appCards = new CardLayout();// يسمح بعرض واجهة وحدة فقط من عدة واجهات عشان انتقل من شاشه الترحيب لشاشه التبويبات
		appCenter = new JPanel(appCards);
		appCenter.add(welcomePanel(), "WELCOME");//يضيف Panel الترحيب
		appCenter.add(tabs, "TABS");
		add(appCenter, BorderLayout.CENTER);

		tabs.addChangeListener(e -> appCards.show(appCenter, "TABS"));//لما المستخدم يضغط على اي تاب بفتحو لحالو وبخفي الترحيب

		appCards.show(appCenter, "WELCOME");//يحدد أول شاشة تظهر وهي الترحيب

		JPanel statusBar = new JPanel(new BorderLayout());
		statusBar.setBorder(new EmptyBorder(6, 12, 8, 12));
		statusLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));//يحدد شكل الخط للـ statusLabel
		statusBar.add(statusLabel, BorderLayout.WEST);
		add(statusBar, BorderLayout.SOUTH);

		refreshInventory();//ينقل البيانات من InventoryService إلى JTable
		refreshReports();//يجهّز بيانات التقارير
		refreshLowStockList(2);//يشيّك على المخزون اذا اقل من 2 يحطها بواجه التحذير

		applyTheme();//يطبّق الألوان:
		setInfo("Welcome! Select a tab to begin.");//يكتب رسالة في شريط الحالة هاي بتكون تحت
	}
//////////////////////////
	private JPanel welcomePanel() {//هي أول شاشة بتطلع لما البرنامج يفتح
		JPanel p = new JPanel(new BorderLayout(12, 12));//المسافات بين العناصر = 12px أفقي وعمودي
		p.setBorder(new EmptyBorder(20, 20, 20, 20));//كل المحتوى يكون بعيد عن حواف الشاشة

		JLabel title = new JLabel("Community Essentials Lite (CEL)", JLabel.CENTER);//العنوان الرئيسي
		title.setFont(new Font("Segoe UI", Font.BOLD, 28));

		JLabel sub = new JLabel("Stage 2 — Java Swing GUI", JLabel.CENTER);
		sub.setFont(new Font("Segoe UI", Font.PLAIN, 14));

		JLabel imageLabel = new JLabel("", JLabel.CENTER);//عشان احط صوره فيه

		ImageIcon icon = new ImageIcon(getClass().getResource("/image/D.jpeg"));//يحمل صورة من داخل المشروع

		Image img = icon.getImage().getScaledInstance(800, 350, Image.SCALE_SMOOTH);//يغيّر حجم الصورة
		imageLabel.setIcon(new ImageIcon(img));//يحط الصورة داخل الـ Label

		JButton start = primaryButton("Start →");
		start.addActionListener(e -> {
			appCards.show(appCenter, "TABS");
			setInfo("Ready.");
		});

		JPanel bottom = new JPanel(new FlowLayout(FlowLayout.CENTER));
		bottom.add(start);

		p.add(title, BorderLayout.NORTH);

		JPanel center = new JPanel(new BorderLayout(8, 8));
		center.add(sub, BorderLayout.NORTH);
		center.add(imageLabel, BorderLayout.CENTER);
		p.add(center, BorderLayout.CENTER);

		p.add(bottom, BorderLayout.SOUTH);
		return p;
	}
////////
	private ImageIcon loadIconFromResources(String path) {//عشان احمل الصوره 
		try {//تحميل الصور ممكن يفشل:
			java.net.URL url = getClass().getResource(path);//يبحث عن الملف داخل: ريسورس
			if (url == null)
				return null;
			return new ImageIcon(url);
		} catch (Exception e) {
			return null;
		}
	}
/////////////////
	private JPanel registerPanel() {
		JPanel p = basePanel(new BorderLayout(10, 10));//بورد لي اوت عشان الفورم يكون بالنص وما تبقى تحت

		JLabel localMsg = new JLabel(" ");//بتحكيلي اذا نجح او لا رساله
		localMsg.setFont(new Font("Segoe UI", Font.PLAIN, 12));

		JPanel form = new JPanel(new GridLayout(0, 2, 10, 10)); //عمود للاسم وعمود للادخال
		form.setBorder(new EmptyBorder(10, 10, 10, 10));

		JTextField householdId = new JTextField();//TextField لإدخال النصوص والأرقام
		JTextField membersCount = new JTextField();
		JCheckBox infant = new JCheckBox("Has Infant");
		JCheckBox elderly = new JCheckBox("Has Elderly");
		JCheckBox medical = new JCheckBox("Has Medical");
		JTextField regDate = new JTextField("2025-12-19");

		JTextField personId = new JTextField();
		JTextField fullName = new JTextField();
		JTextField phone = new JTextField();
		JTextField nationalId = new JTextField();
		JTextField gender = new JTextField("M/F");
		JTextField dob = new JTextField("2000-01-01");
		JTextField occupation = new JTextField();
		JTextField address = new JTextField();
		JTextField income = new JTextField("0");
		JCheckBox employed = new JCheckBox("Employed");

		form.add(new JLabel("Household ID:"));
		form.add(householdId);
		form.add(new JLabel("Members Count:"));
		form.add(membersCount);

		form.add(new JLabel("Special Needs:"));
		JPanel needs = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));//عشان نحط أكتر من CheckBox بنفس السطر
		needs.add(infant);
		needs.add(elderly);
		needs.add(medical);
		form.add(needs);

		form.add(new JLabel("Registered Date (yyyy-mm-dd):"));
		form.add(regDate);

		form.add(new JLabel("Head Person ID:"));
		form.add(personId);
		form.add(new JLabel("Head Full Name:"));
		form.add(fullName);
		form.add(new JLabel("Head Phone:"));
		form.add(phone);
		form.add(new JLabel("Head National ID:"));
		form.add(nationalId);
		form.add(new JLabel("Head Gender:"));
		form.add(gender);
		form.add(new JLabel("Head DOB (yyyy-mm-dd):"));
		form.add(dob);
		form.add(new JLabel("Occupation:"));
		form.add(occupation);
		form.add(new JLabel("Address:"));
		form.add(address);
		form.add(new JLabel("Monthly Income:"));
		form.add(income);
		form.add(new JLabel("Employment:"));
		form.add(employed);

		JButton btn = primaryButton("Register");//كبسه الريجستر 
		btn.addActionListener(e -> {//لما المستخدم يكبس زر Register → نفّذ اللي جوّا
			try {// في حال دخل المسخدم اشي غلط او ترك اشي فاضي ما يعمل ايرور بس يحلها
				String hid = require(householdId.getText(), "Household ID");//يتأكد إن Household ID مش فاضي
				int mc = positiveInt(membersCount.getText(), "Members Count");// عددالافراد يكونو رقم موجب غير هيك يعمل خطا
				String rdate = require(regDate.getText(), "Registered Date");//يتأكد إن تاريخ التسجيل موجود

				HouseholdHead head = new HouseholdHead(require(personId.getText(), "Person ID"),//هون جمعنا كل بيانات رب الأسرة بكائن واحد:
						require(fullName.getText(), "Full Name"), require(phone.getText(), "Phone"),
						require(nationalId.getText(), "National ID"), require(gender.getText(), "Gender"),
						require(dob.getText(), "DOB"), occupation.getText().trim(), address.getText().trim(),
						positiveDouble(income.getText(), "Monthly Income"), employed.isSelected());

				Household h = new Household(hid, mc, infant.isSelected(), elderly.isSelected(), medical.isSelected(),//يعني العائلة صارت كائن كامل جاهز.
						rdate, head);
				registryService.register(h);//هون فعليًا العائلة تنضاف للنظام

				setSuccess("Household registered successfully: " + hid);//رسالة نجاح بشريط الحالة تحت
				setLocalMsg(localMsg, "✔ Registered successfully.", SUCCESS);//رسالة نجاح داخل نفس التبويب
			} catch (Exception ex) {//أي مشكلة بالإدخال
				setError(ex.getMessage());
				setLocalMsg(localMsg, "✖ " + ex.getMessage(), DANGER);//رسالة حمراء داخل التبويب وبتحكيلو شو الغلط
			}
		});

		JPanel bottom = new JPanel(new BorderLayout());//Panel تحت الفورم رساله على اليسار وزر عليمين
		bottom.setBorder(new EmptyBorder(0, 10, 10, 10));
		bottom.add(localMsg, BorderLayout.WEST);//رسالة النجاح / الخطأ تطلع على اليسار

		JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT));//زر Register يكون على اليمين وتحت
		right.add(btn);
		bottom.add(right, BorderLayout.EAST);

		p.add(form, BorderLayout.CENTER);//الفورم بالنص
		p.add(bottom, BorderLayout.SOUTH);//زر تحت

		return p;
	}
/////////////////////////////////////////////////////////////////////////////////////////////////
	private JPanel donationPanel() {
		JPanel p = basePanel(new BorderLayout(10, 10));

		JLabel localMsg = new JLabel(" ");//لعرض رساله خطا او صح
		localMsg.setFont(new Font("Segoe UI", Font.PLAIN, 12));

		JPanel form = new JPanel(new GridLayout(0, 2, 10, 10));//اعملنا عمودين واحد للاسم مقابله مربع للادخال
		form.setBorder(new EmptyBorder(10, 10, 10, 10));

		JTextField donationId = new JTextField();
		JTextField donorName = new JTextField();
		JTextField receivedDate = new JTextField("2025-12-19");
		JTextField category = new JTextField("Blanket");
		JTextField qty = new JTextField("1");

		form.add(new JLabel("Donation ID:"));
		form.add(donationId);
		form.add(new JLabel("Donor Name:"));
		form.add(donorName);
		form.add(new JLabel("Received Date (yyyy-mm-dd):"));
		form.add(receivedDate);
		form.add(new JLabel("Category:"));
		form.add(category);
		form.add(new JLabel("Quantity:"));
		form.add(qty);

		JButton btn = primaryButton("Add Donation");//زر رئيسي لإضافة التبرع
		btn.addActionListener(e -> {//لما المستخدم يكبس Add Donation → نفّذ اللي جاي
			try {
				String did = require(donationId.getText(), "Donation ID");
				String dn = require(donorName.getText(), "Donor Name");
				String d = require(receivedDate.getText(), "Received Date");
				String cat = require(category.getText(), "Category");
				int q = positiveInt(qty.getText(), "Quantity");

				Donation donation = new Donation(did, dn, d, cat, q);//جمعنا بيانات التبرع بكائن واحد
				inventoryService.addDonation(donation);//بضيف التبرع وبزيد الكمية بالمخزون حسب الـ Category

				refreshInventory();//نحدّث جدول المخزون
				refreshLowStockList(2);//نحدّث قائمة النقص (Low Stock)

				setSuccess("Donation added. Stock updated (" + cat + " + " + q + ")");//رسالة نجاح
				setLocalMsg(localMsg, "✔ Donation added and stock updated.", SUCCESS);//توضح إنو المخزون اتحدث
			} catch (Exception ex) {//اي خطا ادخال يعطيني رساله حمرا خطا ووبينلي وين
				setError(ex.getMessage());
				setLocalMsg(localMsg, "✖ " + ex.getMessage(), DANGER);
			}
		});

		JPanel bottom = new JPanel(new BorderLayout());
		bottom.setBorder(new EmptyBorder(0, 10, 10, 10));//عشان ما يكون لازق بالحواف
		bottom.add(localMsg, BorderLayout.WEST);//بتعرض رسالة نجاح أو خطأ

		JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT));//يخلي الزر على اليمين
		right.add(btn);//أضفنا زر Add Donation داخل Panel اليمين
		bottom.add(right, BorderLayout.EAST);//حطّينا Panel الزر على يمين الشريط السفلي

		p.add(form, BorderLayout.CENTER);
		p.add(bottom, BorderLayout.SOUTH);

		return p;
	}
///////////////////////////////////////////////////////////////////////////////
	private JPanel inventoryPanel() {
		JPanel p = basePanel(new BorderLayout(10, 10));// لترتيب فوق زر تحت نص

		JTable table = new JTable(inventoryModel);// مربوط بالمخزون اي تغيير بتغير هون
		JScrollPane sp = new JScrollPane(table);
		sp.setBorder(new EmptyBorder(10, 10, 10, 10));

		JPanel lowStockPanel = new JPanel(new BorderLayout(8, 8));//خاص بالتحذيرات عنوان فوق نص بنص وزر تحت
		lowStockPanel.setBorder(new EmptyBorder(10, 10, 10, 10));

		JLabel lowTitle = new JLabel("⚠ Low Stock (<= 2)");//بوضح التحذير
		lowTitle.setFont(new Font("Segoe UI", Font.BOLD, 14));

		lowStockList.setVisibleRowCount(12);
		JScrollPane lowSP = new JScrollPane(lowStockList);//فيها المواد الناقصة

		JButton refreshLow = new JButton("Refresh Warnings");//لما اكبس عليه بحدث البيانات من خلال اعاده الفحص  وبطلع رساله تحت
		refreshLow.setFocusPainted(false);
		refreshLow.addActionListener(e -> {
			refreshLowStockList(2);
			setInfo("Low stock warnings refreshed.");
		});

		lowStockPanel.add(lowTitle, BorderLayout.NORTH);//نص فوق
		lowStockPanel.add(lowSP, BorderLayout.CENTER);//القائمه
		lowStockPanel.add(refreshLow, BorderLayout.SOUTH);//الزر

		JButton refresh = new JButton("Refresh Inventory");//تحديث للمخزون
		refresh.setFocusPainted(false);
		refresh.addActionListener(e -> {
			refreshInventory();
			refreshLowStockList(2);
			setInfo("Inventory refreshed.");
		});

		JPanel top = new JPanel(new FlowLayout(FlowLayout.RIGHT));
		top.add(refresh);

		JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, sp, lowStockPanel);// يمين تحذير وشمال الجداوال
		split.setResizeWeight(0.72);//الكميه الكبيره للجداول

		p.add(top, BorderLayout.NORTH);//زر فوق
		p.add(split, BorderLayout.CENTER);//الجداول والتحذيرات بالنص
		return p;
	}
////////////////////////////////////////////////////////////////////////////////////////////////
	private JPanel priorityPanel() {
		JPanel p = basePanel(new BorderLayout(10, 10));

		JLabel localMsg = new JLabel(" ");
		localMsg.setFont(new Font("Segoe UI", Font.PLAIN, 12));

		JPanel form = new JPanel(new GridLayout(0, 2, 10, 10));
		form.setBorder(new EmptyBorder(10, 10, 10, 10));

		JTextField householdId = new JTextField();
		JLabel scoreLbl = new JLabel("—");//هذا المكان اللي تطلع فيه نتيجة الأولوية
		scoreLbl.setFont(new Font("Segoe UI", Font.BOLD, 18));

		form.add(new JLabel("Household ID:"));
		form.add(householdId);
		form.add(new JLabel("Priority Score:"));
		form.add(scoreLbl);

		JButton btn = primaryButton("Compute");//زر لحساب الأولوية.
		btn.addActionListener(e -> {
			try {
				String hid = require(householdId.getText(), "Household ID");
				Household h = registryService.find(hid);
				if (h == null)
					throw new Exception("Household not found: " + hid);

				int score = priorityPolicy.score(h) + h.getMembersCount();

				scoreLbl.setText(String.valueOf(score));
				setSuccess("Priority computed for " + hid + " = " + score);
				setLocalMsg(localMsg, "✔ Computed.", SUCCESS);
			} catch (Exception ex) {
				setError(ex.getMessage());
				setLocalMsg(localMsg, "✖ " + ex.getMessage(), DANGER);
			}
		});

		JPanel bottom = new JPanel(new BorderLayout());
		bottom.setBorder(new EmptyBorder(0, 10, 10, 10));
		bottom.add(localMsg, BorderLayout.WEST);

		JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT));
		right.add(btn);
		bottom.add(right, BorderLayout.EAST);

		p.add(form, BorderLayout.CENTER);
		p.add(bottom, BorderLayout.SOUTH);
		return p;
	}
/////////////////////////////////////////////////////////////////////////////////
	private JPanel issuancePanelWizard() {
		JPanel root = basePanel(new BorderLayout(10, 10));

		JLabel wizardTitle = new JLabel("Issuance Wizard (Step-by-step)");
		wizardTitle.setFont(new Font("Segoe UI", Font.BOLD, 14));
		wizardTitle.setBorder(new EmptyBorder(8, 10, 0, 10));
		root.add(wizardTitle, BorderLayout.NORTH);

		CardLayout wizardCards = new CardLayout();//نبدّل بين Step 1 / Step 2 / Step 3
		JPanel wizardCenter = new JPanel(wizardCards);

		JTextField householdId = new JTextField();
		JTextField date = new JTextField("2025-12-19");
		JTextField category = new JTextField("Blanket");
		JTextField qty = new JTextField("1");

		JLabel liveInfo = new JLabel(" ");
		liveInfo.setFont(new Font("Segoe UI", Font.PLAIN, 12));

		JLabel confirmSummary = new JLabel(" ");
		confirmSummary.setFont(new Font("Segoe UI", Font.PLAIN, 13));

		JLabel localMsg = new JLabel(" ");
		localMsg.setFont(new Font("Segoe UI", Font.PLAIN, 12));

		JPanel step1 = basePanel(new BorderLayout(10, 10));
		step1.setBorder(new EmptyBorder(10, 10, 10, 10));
		JPanel s1form = new JPanel(new GridLayout(0, 2, 10, 10));
		s1form.add(new JLabel("Household ID:"));
		s1form.add(householdId);
		s1form.add(new JLabel("Issuance Date (yyyy-mm-dd):"));
		s1form.add(date);
		step1.add(s1form, BorderLayout.CENTER);

		JPanel step2 = basePanel(new BorderLayout(10, 10));
		step2.setBorder(new EmptyBorder(10, 10, 10, 10));
		JPanel s2form = new JPanel(new GridLayout(0, 2, 10, 10));
		s2form.add(new JLabel("Category:"));
		s2form.add(category);
		s2form.add(new JLabel("Quantity:"));
		s2form.add(qty);
		step2.add(s2form, BorderLayout.CENTER);

		JPanel infoBox = new JPanel(new BorderLayout());
		infoBox.setBorder(new EmptyBorder(10, 0, 0, 0));
		infoBox.add(liveInfo, BorderLayout.CENTER);
		step2.add(infoBox, BorderLayout.SOUTH);

		JPanel step3 = basePanel(new BorderLayout(10, 10));
		step3.setBorder(new EmptyBorder(10, 10, 10, 10));
		confirmSummary.setVerticalAlignment(SwingConstants.TOP);

		JPanel box = new JPanel(new BorderLayout());
		box.setBorder(BorderFactory.createTitledBorder("Confirm Details"));
		box.add(confirmSummary, BorderLayout.CENTER);
		step3.add(box, BorderLayout.CENTER);

		wizardCenter.add(step1, "S1");//كل خطوة باسم
		wizardCenter.add(step2, "S2");
		wizardCenter.add(step3, "S3");

		root.add(wizardCenter, BorderLayout.CENTER);

		JButton back = new JButton("← Back");
		JButton next = primaryButton("Next →");
		JButton issue = primaryButton("Issue Now");
		issue.setEnabled(false);//ممنوع الصرف إلا بالخطوة الأخيرة

		back.setFocusPainted(false);

		wizardCards.show(wizardCenter, "S1");//نبدأ بالخطوة الأولى
		back.setEnabled(false);

		final String[] step = { "S1" };//متغير يعرف إحنا بأي خطوة

		back.addActionListener(e -> {
			if ("S2".equals(step[0])) {//هل إحنا حاليًا بالـ Step 2؟
				wizardCards.show(wizardCenter, "S1");
				step[0] = "S1";
				back.setEnabled(false);//بنعطّل زر Backما في خطوة قبل Step 1
				next.setEnabled(true);
				issue.setEnabled(false);//لأنه الصرف ممنوع إلا بالخطوة الأخيرة
				setLocalMsg(localMsg, " ", LIGHT_MUTED);
			} else if ("S3".equals(step[0])) {
				wizardCards.show(wizardCenter, "S2");
				step[0] = "S2";
				back.setEnabled(true);//نخلي زر Back شغال
				next.setEnabled(true);
				issue.setEnabled(false);
				setLocalMsg(localMsg, " ", LIGHT_MUTED);//نبدأ من جديد بدون تحذيرات
			}
		});

		Runnable updateLiveInfo = () -> {//دالة بتشتغل بالخطوة الثانية
			try {
				String hid = require(householdId.getText(), "Household ID");
				require(date.getText(), "Date");
				String cat = require(category.getText(), "Category");
				int q = positiveInt(qty.getText(), "Quantity");

				Household h = registryService.find(hid);
				if (h == null)
					throw new Exception("Household not found: " + hid);

				int stock = inventoryService.getStockByCategory(cat);

				liveInfo.setText("Stock available: " + stock + " | Quota & rules will be checked on issue.");
				liveInfo.setForeground(stock < q ? DANGER : LIGHT_MUTED);

			} catch (Exception ex) {
				liveInfo.setText("✖ " + ex.getMessage());
				liveInfo.setForeground(DANGER);
			}
		};
		
		next.addActionListener(e -> {
			try {
				if ("S1".equals(step[0])) {
					String hid = require(householdId.getText(), "Household ID");
					require(date.getText(), "Date");

					Household h = registryService.find(hid);
					if (h == null)
						throw new Exception("Household not found: " + hid);

					wizardCards.show(wizardCenter, "S2");
					step[0] = "S2";
					back.setEnabled(true);
					issue.setEnabled(false);
					setLocalMsg(localMsg, "Step 2: Enter category and quantity.", LIGHT_MUTED);
					setInfo("Issuance step 2.");

				} else if ("S2".equals(step[0])) {
					updateLiveInfo.run();

					String hid = require(householdId.getText(), "Household ID");
					String d = require(date.getText(), "Date");
					String cat = require(category.getText(), "Category");
					int q = positiveInt(qty.getText(), "Quantity");

					int stock = inventoryService.getStockByCategory(cat);

					String html = "<html>" + "<b>Household ID:</b> " + hid + "<br/>" + "<b>Date:</b> " + d + "<br/>"
							+ "<b>Category:</b> " + cat + "<br/>" + "<b>Quantity:</b> " + q + "<br/>"
							+ "<b>Stock now:</b> " + stock + "<br/>"
							+ "<br/><span style='color:gray'>Note: Quota rules & stock check will be enforced on Issue.</span>"
							+ "</html>";
					confirmSummary.setText(html);

					wizardCards.show(wizardCenter, "S3");
					step[0] = "S3";
					next.setEnabled(false);
					issue.setEnabled(true);
					setLocalMsg(localMsg, "Step 3: Confirm and issue.", LIGHT_MUTED);
					setInfo("Issuance step 3 (confirm).");
				}
			} catch (Exception ex) {
				setError(ex.getMessage());
				setLocalMsg(localMsg, "✖ " + ex.getMessage(), DANGER);
			}
		});

		issue.addActionListener(e -> {
			try {
				String hid = require(householdId.getText(), "Household ID");
				String d = require(date.getText(), "Date");
				String cat = require(category.getText(), "Category");
				int q = positiveInt(qty.getText(), "Quantity");

				Household h = registryService.find(hid);
				if (h == null)
					throw new Exception("Household not found: " + hid);

				int stock = inventoryService.getStockByCategory(cat);
				if (stock < q)
					throw new Exception("Not enough stock. Available: " + stock + ", requested: " + q);

				boolean ok = quotaPolicy.withinQuota(hid, cat, q, d, issuanceService, h);
				if (!ok)
					throw new Exception("Quota exceeded / conditions not met for category: " + cat);

				String issuanceId = "IS-" + issuanceCounter++;
				Issuance is = new Issuance(issuanceId, hid, d, cat, q);
				issuanceService.addIssuance(is);

				boolean decOk = inventoryService.decrementStockIfPossible(cat, q);
				if (!decOk)
					throw new Exception("Stock changed. Not enough items now.");

				refreshInventory();
				refreshReports();
				refreshLowStockList(2);

				setSuccess("Issued successfully. Issuance ID: " + issuanceId);
				setLocalMsg(localMsg, "✔ Issued successfully: " + issuanceId, SUCCESS);

				wizardCards.show(wizardCenter, "S1");
				step[0] = "S1";
				back.setEnabled(false);
				next.setEnabled(true);
				issue.setEnabled(false);

			} catch (Exception ex) {
				setError(ex.getMessage());
				setLocalMsg(localMsg, "✖ " + ex.getMessage(), DANGER);
			}
		});

		JPanel bottom = new JPanel(new BorderLayout());
		bottom.setBorder(new EmptyBorder(0, 10, 10, 10));

		JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT));
		left.add(localMsg);

		JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT));
		right.add(back);
		right.add(next);
		right.add(issue);

		bottom.add(left, BorderLayout.WEST);
		bottom.add(right, BorderLayout.EAST);

		root.add(bottom, BorderLayout.SOUTH);

		setLocalMsg(localMsg, "Step 1: Enter household & date.", LIGHT_MUTED);
		return root;
	}
////////////////////////////////////////////////////////////////
	private JPanel reportsPanel() {
		JPanel p = basePanel(new BorderLayout(10, 10));

		JTable table = new JTable(issuanceModel);
		JScrollPane sp = new JScrollPane(table);
		sp.setBorder(new EmptyBorder(10, 10, 10, 10));

		JButton refresh = new JButton("Refresh");
		refresh.setFocusPainted(false);
		refresh.addActionListener(e -> {
			refreshReports();
			setInfo("Reports refreshed.");
		});

		reportFilterHouseholdId.setColumns(12);
		JButton filter = primaryButton("Filter");
		JButton clear = new JButton("Clear Filter");

		filter.addActionListener(e -> {
			try {
				String hid = require(reportFilterHouseholdId.getText(), "Household ID");
				issuanceModel.setRowCount(0);
				ArrayList<Issuance> list = issuanceService.getIssuancesByHousehold(hid);
				for (Issuance is : list)
					addIssuanceRow(is);
				setSuccess("Filtered reports for household: " + hid);
			} catch (Exception ex) {
				setError(ex.getMessage());
			}
		});

		clear.addActionListener(e -> {
			reportFilterHouseholdId.setText("");
			refreshReports();
			setInfo("Filter cleared.");
		});

		JPanel top = new JPanel(new FlowLayout(FlowLayout.RIGHT));
		top.add(new JLabel("Household ID:"));
		top.add(reportFilterHouseholdId);
		top.add(filter);
		top.add(clear);
		top.add(refresh);

		p.add(top, BorderLayout.NORTH);
		p.add(sp, BorderLayout.CENTER);
		return p;
	}
//////////////////////////////////
	private JPanel basePanel(LayoutManager lm) {
		JPanel p = new JPanel(lm);
		p.setBorder(new EmptyBorder(10, 10, 10, 10));//مسافة داخلية من كل الجهات
		return p;
	}

	private JButton primaryButton(String text) {//دالة تنشئ زر أساسي موحّد
		JButton b = new JButton(text);
		b.setFocusPainted(false);//نلغي الإطار الأزرق عند الكبس (شغلة شكلية)
		b.setBackground(PRIMARY);//لون الزر أزرق
		b.setForeground(Color.WHITE);
		return b;
	}
////////////////
	private void refreshInventory() {//لتحديث جدول المخزون
		inventoryModel.setRowCount(0);//نمسح كل الصفوف القديمة
		ArrayList<Item> items = inventoryService.listItems();
		for (Item it : items) {
			inventoryModel
					.addRow(new Object[] { it.getItemId(), it.getName(), it.getCategory(), it.getQuantityOnHand() });
		}
	}
/////////////////
	private void refreshReports() {
		issuanceModel.setRowCount(0);
		ArrayList<Issuance> list = issuanceService.getAllIssuances();
		for (Issuance is : list)
			addIssuanceRow(is);
	}
/////////////////
	private void refreshLowStockList(int threshold) {
		lowStockListModel.clear();
		ArrayList<Item> items = inventoryService.listItems();

		boolean any = false;//نعرف إذا في مواد ناقصة أو لا
		for (Item it : items) {
			if (it.getQuantityOnHand() <= threshold) {
				any = true;
				lowStockListModel.addElement(it.getCategory() + " — Qty: " + it.getQuantityOnHand());
			}
		}
		if (!any)
			lowStockListModel.addElement("No low-stock warnings.");//إذا ما في ولا مادة ناقصة
	}

	private void addIssuanceRow(Issuance is) {//تضيف صف واحد للتقارير
		issuanceModel.addRow(new Object[] { is.getIssuanceId(), is.getHouseholdId(), is.getDate(), is.getCategory(),
				is.getQuantity() });
	}
////////////////
	private void setSuccess(String msg) {
		statusLabel.setText("✔ " + msg);
		statusLabel.setForeground(SUCCESS);
	}
///////////////
	private void setError(String msg) {
		statusLabel.setText("✖ " + msg);
		statusLabel.setForeground(DANGER);
	}
/////////////////
	private void setInfo(String msg) {//رساله عامه
		statusLabel.setText("ℹ " + msg);
		statusLabel.setForeground(LIGHT_MUTED);
	}
/////////////////
	private void setLocalMsg(JLabel lbl, String msg, Color color) {
		lbl.setText(msg);
		lbl.setForeground(color);
	}

	private void applyTheme() {
		getContentPane().setBackground(LIGHT_BG);
		applyThemeRec(this.getContentPane());
		statusLabel.setForeground(LIGHT_MUTED);
		repaint();
	}

	private void applyThemeRec(Component c) {//تغيّر ألوان:
		if (c instanceof JPanel) {
			c.setBackground(LIGHT_PANEL);
			c.setForeground(LIGHT_TEXT);
		} else if (c instanceof JScrollPane || c instanceof JSplitPane) {
			c.setBackground(LIGHT_BG);
			c.setForeground(LIGHT_TEXT);
		} else if (c instanceof JTabbedPane) {
			c.setBackground(LIGHT_BG);
			c.setForeground(LIGHT_TEXT);
		} else if (c instanceof JTable) {
			c.setBackground(LIGHT_PANEL);
			c.setForeground(LIGHT_TEXT);
		} else if (c instanceof JList) {
			c.setBackground(LIGHT_PANEL);
			c.setForeground(LIGHT_TEXT);
		} else if (c instanceof JLabel) {
			if (((JLabel) c).getForeground() == null || ((JLabel) c).getForeground().equals(Color.BLACK)
					|| ((JLabel) c).getForeground().equals(Color.DARK_GRAY)) {
				c.setForeground(LIGHT_TEXT);
			}
		} else if (c instanceof JTextField) {
			c.setBackground(Color.WHITE);
			c.setForeground(LIGHT_TEXT);
		} else if (c instanceof JCheckBox) {
			c.setBackground(LIGHT_PANEL);
			c.setForeground(LIGHT_TEXT);
		} else if (c instanceof JButton) {
			JButton b = (JButton) c;
			if (b.getBackground() == null || !b.getBackground().equals(PRIMARY)) {
				b.setBackground(new Color(230, 233, 236));
				b.setForeground(LIGHT_TEXT);
			}
		}

		if (c instanceof Container) {
			for (Component child : ((Container) c).getComponents()) {
				applyThemeRec(child);
			}
		}
	}

	private String require(String s, String field) throws Exception {//تحقق إن الحقل مش فاضي
		if (s == null || s.trim().isEmpty())
			throw new Exception(field + " is required.");
		return s.trim();
	}
//////////////////
	private int positiveInt(String s, String field) throws Exception {//رقم اكبر من صفر
		try {
			int v = Integer.parseInt(require(s, field));
			if (v <= 0)
				throw new Exception(field + " must be > 0.");
			return v;
		} catch (NumberFormatException ex) {
			throw new Exception(field + " must be an integer.");
		}
	}
//////////////////
	private double positiveDouble(String s, String field) throws Exception {
		try {
			double v = Double.parseDouble(require(s, field));
			if (v < 0)
				throw new Exception(field + " must be >= 0.");
			return v;
		} catch (NumberFormatException ex) {
			throw new Exception(field + " must be a number.");
		}
	}
}
