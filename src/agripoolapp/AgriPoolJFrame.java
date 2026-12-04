package agripoolapp;

/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

/**
 *
 * @author lab620
 */
public class AgriPoolJFrame extends javax.swing.JFrame {

    /**
     * Creates new form AgriPoolJFrame
     */
    public AgriPoolJFrame() {
        initComponents();
        
        javax.swing.ImageIcon rawIcon = new javax.swing.ImageIcon(
        getClass().getResource("/images/agripool_image.png"));
        java.awt.Image scaledImg = rawIcon.getImage().getScaledInstance(300, 300, java.awt.Image.SCALE_SMOOTH);
        lblHeroImage.setIcon(new javax.swing.ImageIcon(scaledImg));
        
        btnPostToMarket.setContentAreaFilled(false);
        btnPostToMarket.setOpaque(true);
        btnBookPool.setContentAreaFilled(false);
        btnBookPool.setOpaque(true);
        
        btnSearch.setContentAreaFilled(false);
        btnSearch.setOpaque(true);
        
        javax.swing.ImageIcon logoRaw = new javax.swing.ImageIcon(
        getClass().getResource("/images/agripool_logo.png"));
        java.awt.Image logoScaled = logoRaw.getImage().getScaledInstance(350, 148, java.awt.Image.SCALE_SMOOTH);
        jLabel11.setIcon(new javax.swing.ImageIcon(logoScaled));

        // =========================================================================
        // [START] CUSTOM FUNCTIONAL CODE: INITIALIZE DROPDOWNS FROM SUPABASE
        // =========================================================================
        java.awt.Dimension fixedImgSize = new java.awt.Dimension(300, 300);
        lblHeroImage.setPreferredSize(fixedImgSize);
        lblHeroImage.setMinimumSize(fixedImgSize);
        lblHeroImage.setMaximumSize(fixedImgSize);
        lblHeroImage.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblHeroImage.setVerticalAlignment(javax.swing.SwingConstants.CENTER);

        cmbType.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Loading..." }));
        cmbItemName.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Loading..." }));
        cmbItemName.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                String selectedItem = (String) cmbItemName.getSelectedItem();
                updateItemImage(selectedItem);
                updateQuantityLabel(selectedItem);
            }
        });
        btnPostToMarket.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                postListingToSupabase();
            }
        });
        loadItemsFromSupabase();
        // =========================================================================
        // [END] CUSTOM FUNCTIONAL CODE: INITIALIZE DROPDOWNS FROM SUPABASE
        // =========================================================================
    }

    // =========================================================================
    // [START] CUSTOM FUNCTIONAL CODE: SUPABASE CONNECTION & DATA LOADING
    // =========================================================================
    private static final String SUPABASE_URL = "https://zvjqpomrpysfxwsfisaz.supabase.co";
    private static final String SUPABASE_ANON_KEY = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6Inp2anFwb21ycHlzZnh3c2Zpc2F6Iiwicm9sZSI6ImFub24iLCJpYXQiOjE3OTYzNTcxNjIsImV4cCI6MjExMTkzMzE2Mn0.hdQ9fgCCZWvxUM0vSa0OJkb7lrI8AbwmqtwWUgs7J24";
    private final java.util.Map<String, java.util.List<String>> categoryItemsMap = new java.util.LinkedHashMap<>();
    private final java.util.Map<String, String> itemUnitMap = new java.util.HashMap<>();

    private void loadItemsFromSupabase() {
        new javax.swing.SwingWorker<java.util.Map<String, java.util.List<String>>, Void>() {
            private final java.util.Map<String, String> loadedUnits = new java.util.HashMap<>();

            @Override
            protected java.util.Map<String, java.util.List<String>> doInBackground() throws Exception {
                java.net.URL url = new java.net.URL(SUPABASE_URL + "/rest/v1/items?select=category,item_name,unit&order=item_id.asc");
                java.net.HttpURLConnection conn = (java.net.HttpURLConnection) url.openConnection();
                conn.setRequestMethod("GET");
                conn.setRequestProperty("apikey", SUPABASE_ANON_KEY);
                conn.setRequestProperty("Authorization", "Bearer " + SUPABASE_ANON_KEY);
                conn.setRequestProperty("Accept", "application/json");

                int status = conn.getResponseCode();
                if (status != 200) {
                    throw new RuntimeException("Supabase HTTP error: " + status);
                }

                StringBuilder sb = new StringBuilder();
                try (java.io.BufferedReader reader = new java.io.BufferedReader(
                        new java.io.InputStreamReader(conn.getInputStream(), java.nio.charset.StandardCharsets.UTF_8))) {
                    String line;
                    while ((line = reader.readLine()) != null) {
                        sb.append(line);
                    }
                }

                java.util.Map<String, java.util.List<String>> result = new java.util.LinkedHashMap<>();
                java.util.regex.Pattern pattern = java.util.regex.Pattern.compile(
                        "\"category\"\\s*:\\s*\"([^\"]+)\"\\s*,\\s*\"item_name\"\\s*:\\s*\"([^\"]+)\"\\s*,\\s*\"unit\"\\s*:\\s*\"([^\"]+)\"");
                java.util.regex.Matcher matcher = pattern.matcher(sb.toString());
                while (matcher.find()) {
                    String category = matcher.group(1);
                    String itemName = matcher.group(2);
                    String unit = matcher.group(3);
                    result.computeIfAbsent(category, k -> new java.util.ArrayList<>()).add(itemName);
                    loadedUnits.put(itemName, unit);
                }
                return result;
            }

            @Override
            protected void done() {
                try {
                    categoryItemsMap.clear();
                    categoryItemsMap.putAll(get());
                    itemUnitMap.clear();
                    itemUnitMap.putAll(loadedUnits);
                    if (categoryItemsMap.isEmpty()) {
                        cmbType.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] {}));
                        cmbItemName.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] {}));
                    } else {
                        String[] categories = categoryItemsMap.keySet().toArray(new String[0]);
                        cmbType.setModel(new javax.swing.DefaultComboBoxModel<>(categories));
                        updateItemNamesForCategory((String) cmbType.getSelectedItem());
                    }
                } catch (Exception ex) {
                    javax.swing.JOptionPane.showMessageDialog(AgriPoolJFrame.this,
                            "Failed to load items from Supabase: " + ex.getMessage(),
                            "Database Error", javax.swing.JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute();
    }
    // =========================================================================
    // [END] CUSTOM FUNCTIONAL CODE: SUPABASE CONNECTION & DATA LOADING
    // =========================================================================

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        tabMain = new javax.swing.JTabbedPane();
        pnlPostListing = new javax.swing.JPanel();
        lblType = new javax.swing.JLabel();
        lblFarmerName = new javax.swing.JLabel();
        lblItemName = new javax.swing.JLabel();
        lblPrice = new javax.swing.JLabel();
        lblQuantity = new javax.swing.JLabel();
        cmbType = new javax.swing.JComboBox<>();
        txtFarmerName = new javax.swing.JTextField();
        cmbItemName = new javax.swing.JComboBox();
        txtPrice = new javax.swing.JTextField();
        txtQuantity = new javax.swing.JTextField();
        btnPostToMarket = new javax.swing.JButton();
        lblHeroImage = new javax.swing.JLabel();
        jLabel11 = new javax.swing.JLabel();
        pnlMarketplace = new javax.swing.JPanel();
        lblFilterCategory = new javax.swing.JLabel();
        cmbFilterType = new javax.swing.JComboBox<>();
        scrListings = new javax.swing.JScrollPane();
        tblListings = new javax.swing.JTable();
        pnlBookingCheckout = new javax.swing.JPanel();
        scrReceiptPreview = new javax.swing.JScrollPane();
        txtReceiptPreview = new javax.swing.JTextArea();
        lblQtyDays = new javax.swing.JLabel();
        txtBuyerName = new javax.swing.JTextField();
        lblBuyerName = new javax.swing.JLabel();
        lblReceiptPreview = new javax.swing.JLabel();
        txtQtyDays = new javax.swing.JTextField();
        btnBookPool = new javax.swing.JButton();
        btnClear = new javax.swing.JButton();
        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        cmbFilterItemName = new javax.swing.JComboBox<>();
        btnSearch = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        tabMain.setBackground(new java.awt.Color(245, 248, 244));
        tabMain.setBorder(javax.swing.BorderFactory.createTitledBorder(null, "List Surplus Inputs or Shared Machinery", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Segoe UI", 1, 16), new java.awt.Color(27, 94, 32))); // NOI18N
        tabMain.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N

        pnlPostListing.setBackground(new java.awt.Color(245, 248, 244));
        pnlPostListing.setForeground(new java.awt.Color(38, 50, 56));

        lblType.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        lblType.setForeground(new java.awt.Color(38, 50, 56));
        lblType.setText("Type:");
        lblType.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(165, 214, 167)), javax.swing.BorderFactory.createEmptyBorder(6, 10, 6, 10)), javax.swing.BorderFactory.createCompoundBorder()));

        lblFarmerName.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        lblFarmerName.setForeground(new java.awt.Color(38, 50, 56));
        lblFarmerName.setText("Name:");
        lblFarmerName.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(165, 214, 167)), javax.swing.BorderFactory.createEmptyBorder(6, 10, 6, 10)), javax.swing.BorderFactory.createCompoundBorder()));

        lblItemName.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        lblItemName.setForeground(new java.awt.Color(38, 50, 56));
        lblItemName.setText("Item Name:");
        lblItemName.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(165, 214, 167)), javax.swing.BorderFactory.createEmptyBorder(6, 10, 6, 10)), javax.swing.BorderFactory.createCompoundBorder()));

        lblPrice.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        lblPrice.setForeground(new java.awt.Color(38, 50, 56));
        lblPrice.setText("Price:");
        lblPrice.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(165, 214, 167)), javax.swing.BorderFactory.createEmptyBorder(6, 10, 6, 10)), javax.swing.BorderFactory.createCompoundBorder()));

        lblQuantity.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        lblQuantity.setForeground(new java.awt.Color(38, 50, 56));
        lblQuantity.setText("Quantity:");
        lblQuantity.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(165, 214, 167)), javax.swing.BorderFactory.createEmptyBorder(6, 10, 6, 10)), javax.swing.BorderFactory.createCompoundBorder()));

        cmbType.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        cmbType.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Seed", "Fertilizer", "Equipment" }));
        cmbType.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(165, 214, 167)), javax.swing.BorderFactory.createEmptyBorder(6, 10, 6, 10)));
        cmbType.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cmbTypeActionPerformed(evt);
            }
        });

        txtFarmerName.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        txtFarmerName.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(165, 214, 167)), javax.swing.BorderFactory.createEmptyBorder(6, 10, 6, 10)));

        cmbItemName.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        cmbItemName.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(165, 214, 167)), javax.swing.BorderFactory.createEmptyBorder(6, 10, 6, 10)));

        txtPrice.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        txtPrice.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(165, 214, 167)), javax.swing.BorderFactory.createEmptyBorder(6, 10, 6, 10)));

        txtQuantity.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        txtQuantity.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(165, 214, 167)), javax.swing.BorderFactory.createEmptyBorder(6, 10, 6, 10)));

        btnPostToMarket.setBackground(new java.awt.Color(46, 125, 50));
        btnPostToMarket.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnPostToMarket.setForeground(new java.awt.Color(255, 255, 255));
        btnPostToMarket.setText("Post to Market");

        lblHeroImage.setMaximumSize(new java.awt.Dimension(300, 300));
        lblHeroImage.setMinimumSize(new java.awt.Dimension(300, 300));

        javax.swing.GroupLayout pnlPostListingLayout = new javax.swing.GroupLayout(pnlPostListing);
        pnlPostListing.setLayout(pnlPostListingLayout);
        pnlPostListingLayout.setHorizontalGroup(
            pnlPostListingLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlPostListingLayout.createSequentialGroup()
                .addGap(42, 42, 42)
                .addGroup(pnlPostListingLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel11, javax.swing.GroupLayout.PREFERRED_SIZE, 489, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(pnlPostListingLayout.createSequentialGroup()
                        .addGroup(pnlPostListingLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addGroup(pnlPostListingLayout.createSequentialGroup()
                                .addGroup(pnlPostListingLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, pnlPostListingLayout.createSequentialGroup()
                                        .addComponent(lblPrice)
                                        .addGap(92, 92, 92))
                                    .addGroup(pnlPostListingLayout.createSequentialGroup()
                                        .addGroup(pnlPostListingLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                            .addComponent(lblType)
                                            .addComponent(lblFarmerName)
                                            .addComponent(lblItemName))
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)))
                                .addGroup(pnlPostListingLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                    .addComponent(txtPrice)
                                    .addComponent(cmbItemName, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                    .addComponent(txtFarmerName)
                                    .addComponent(cmbType, 0, 131, Short.MAX_VALUE)))
                            .addGroup(pnlPostListingLayout.createSequentialGroup()
                                .addComponent(lblQuantity)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(txtQuantity, javax.swing.GroupLayout.PREFERRED_SIZE, 131, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addComponent(btnPostToMarket, javax.swing.GroupLayout.Alignment.TRAILING))
                        .addGap(74, 74, 74)
                        .addComponent(lblHeroImage, javax.swing.GroupLayout.PREFERRED_SIZE, 474, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(72, Short.MAX_VALUE))
        );
        pnlPostListingLayout.setVerticalGroup(
            pnlPostListingLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlPostListingLayout.createSequentialGroup()
                .addGap(34, 34, 34)
                .addGroup(pnlPostListingLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblHeroImage, javax.swing.GroupLayout.PREFERRED_SIZE, 300, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(pnlPostListingLayout.createSequentialGroup()
                        .addGroup(pnlPostListingLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(lblType)
                            .addComponent(cmbType, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(pnlPostListingLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(lblFarmerName)
                            .addComponent(txtFarmerName, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addGroup(pnlPostListingLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(lblItemName)
                            .addComponent(cmbItemName, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(pnlPostListingLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(lblPrice)
                            .addComponent(txtPrice, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(pnlPostListingLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(lblQuantity)
                            .addComponent(txtQuantity, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(18, 18, 18)
                        .addComponent(btnPostToMarket)))
                .addGap(26, 26, 26)
                .addComponent(jLabel11, javax.swing.GroupLayout.PREFERRED_SIZE, 104, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(17, Short.MAX_VALUE))
        );

        tabMain.addTab("Post Listing", pnlPostListing);

        pnlMarketplace.setBackground(new java.awt.Color(245, 248, 244));

        lblFilterCategory.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        lblFilterCategory.setForeground(new java.awt.Color(38, 50, 56));
        lblFilterCategory.setText("Select");

        cmbFilterType.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        cmbFilterType.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "All", "Seed", "Fertilizer", "Equipment" }));
        cmbFilterType.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cmbFilterTypeActionPerformed(evt);
            }
        });

        tblListings.setBackground(new java.awt.Color(245, 248, 244));
        tblListings.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        tblListings.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Serial No", "Item Type", "Item Name", "Lister", "Price", "Available Quantity"
            }
        ));
        tblListings.setRowHeight(28);
        tblListings.setSelectionBackground(new java.awt.Color(200, 230, 201));
        scrListings.setViewportView(tblListings);

        pnlBookingCheckout.setBackground(new java.awt.Color(255, 255, 255));
        pnlBookingCheckout.setBorder(javax.swing.BorderFactory.createTitledBorder(null, "Booking And Pool Checkout", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Segoe UI", 1, 14), new java.awt.Color(46, 125, 50))); // NOI18N

        txtReceiptPreview.setEditable(false);
        txtReceiptPreview.setBackground(new java.awt.Color(252, 252, 248));
        txtReceiptPreview.setColumns(20);
        txtReceiptPreview.setFont(new java.awt.Font("Consolas", 0, 12)); // NOI18N
        txtReceiptPreview.setRows(5);
        scrReceiptPreview.setViewportView(txtReceiptPreview);

        lblQtyDays.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        lblQtyDays.setForeground(new java.awt.Color(38, 50, 56));
        lblQtyDays.setText("Qty / Days:");

        txtBuyerName.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        txtBuyerName.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtBuyerNameActionPerformed(evt);
            }
        });

        lblBuyerName.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        lblBuyerName.setForeground(new java.awt.Color(38, 50, 56));
        lblBuyerName.setText("Buyer Name:");

        lblReceiptPreview.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        lblReceiptPreview.setForeground(new java.awt.Color(38, 50, 56));
        lblReceiptPreview.setText("Receipt Preview:");

        txtQtyDays.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        txtQtyDays.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtQtyDaysActionPerformed(evt);
            }
        });

        btnBookPool.setBackground(new java.awt.Color(46, 125, 50));
        btnBookPool.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnBookPool.setForeground(new java.awt.Color(255, 255, 255));
        btnBookPool.setText("Book / Pool");

        btnClear.setBackground(new java.awt.Color(235, 240, 235));
        btnClear.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnClear.setForeground(new java.awt.Color(46, 125, 50));
        btnClear.setText("Clear");
        btnClear.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnClearActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout pnlBookingCheckoutLayout = new javax.swing.GroupLayout(pnlBookingCheckout);
        pnlBookingCheckout.setLayout(pnlBookingCheckoutLayout);
        pnlBookingCheckoutLayout.setHorizontalGroup(
            pnlBookingCheckoutLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlBookingCheckoutLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(pnlBookingCheckoutLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblQtyDays)
                    .addComponent(lblBuyerName)
                    .addComponent(lblReceiptPreview))
                .addGap(28, 28, 28)
                .addGroup(pnlBookingCheckoutLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(txtBuyerName, javax.swing.GroupLayout.PREFERRED_SIZE, 95, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtQtyDays, javax.swing.GroupLayout.PREFERRED_SIZE, 95, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(scrReceiptPreview, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
            .addGroup(pnlBookingCheckoutLayout.createSequentialGroup()
                .addGap(22, 22, 22)
                .addComponent(btnBookPool)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(btnClear)
                .addGap(38, 38, 38))
        );
        pnlBookingCheckoutLayout.setVerticalGroup(
            pnlBookingCheckoutLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlBookingCheckoutLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(pnlBookingCheckoutLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblBuyerName)
                    .addComponent(txtBuyerName, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(pnlBookingCheckoutLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txtQtyDays, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblQtyDays))
                .addGap(18, 18, 18)
                .addGroup(pnlBookingCheckoutLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblReceiptPreview)
                    .addComponent(scrReceiptPreview, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 50, Short.MAX_VALUE)
                .addGroup(pnlBookingCheckoutLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnBookPool)
                    .addComponent(btnClear))
                .addGap(15, 15, 15))
        );

        jLabel1.setText("Item Type:");

        jLabel2.setText("Item Name:");

        cmbFilterItemName.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));

        btnSearch.setBackground(new java.awt.Color(46, 125, 50));
        btnSearch.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnSearch.setForeground(new java.awt.Color(255, 255, 255));
        btnSearch.setText("Search");

        javax.swing.GroupLayout pnlMarketplaceLayout = new javax.swing.GroupLayout(pnlMarketplace);
        pnlMarketplace.setLayout(pnlMarketplaceLayout);
        pnlMarketplaceLayout.setHorizontalGroup(
            pnlMarketplaceLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlMarketplaceLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(pnlMarketplaceLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pnlMarketplaceLayout.createSequentialGroup()
                        .addComponent(scrListings, javax.swing.GroupLayout.PREFERRED_SIZE, 583, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(8, 8, 8)
                        .addComponent(pnlBookingCheckout, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addGroup(pnlMarketplaceLayout.createSequentialGroup()
                        .addComponent(lblFilterCategory, javax.swing.GroupLayout.PREFERRED_SIZE, 62, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 67, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(cmbFilterType, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(34, 34, 34)
                        .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 70, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(cmbFilterItemName, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(35, 35, 35)
                        .addComponent(btnSearch)
                        .addGap(0, 0, Short.MAX_VALUE)))
                .addGap(39, 39, 39))
        );
        pnlMarketplaceLayout.setVerticalGroup(
            pnlMarketplaceLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlMarketplaceLayout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addGroup(pnlMarketplaceLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblFilterCategory)
                    .addComponent(cmbFilterType, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel1)
                    .addComponent(jLabel2)
                    .addComponent(cmbFilterItemName, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnSearch))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(pnlMarketplaceLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(pnlBookingCheckout, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(scrListings, javax.swing.GroupLayout.PREFERRED_SIZE, 395, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(0, 36, Short.MAX_VALUE))
        );

        tabMain.addTab("Marketplace & Pool", pnlMarketplace);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(tabMain, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(14, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(tabMain, javax.swing.GroupLayout.PREFERRED_SIZE, 545, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(19, Short.MAX_VALUE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void cmbTypeActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbTypeActionPerformed
        // =====================================================================
        // [START] CUSTOM FUNCTIONAL CODE: UPDATE ITEM NAMES ON TYPE CHANGE
        // =====================================================================
        updateItemNamesForCategory((String) cmbType.getSelectedItem());
        // =====================================================================
        // [END] CUSTOM FUNCTIONAL CODE: UPDATE ITEM NAMES ON TYPE CHANGE
        // =====================================================================
    }//GEN-LAST:event_cmbTypeActionPerformed

    // =========================================================================
    // [START] CUSTOM FUNCTIONAL CODE: POPULATE ITEM NAME DROPDOWN HELPER
    // =========================================================================
    private void updateItemNamesForCategory(String category) {
        java.util.List<String> list = categoryItemsMap.get(category);
        String[] items = (list != null) ? list.toArray(new String[0]) : new String[] {};
        cmbItemName.setModel(new javax.swing.DefaultComboBoxModel<>(items));
        String selectedItem = (String) cmbItemName.getSelectedItem();
        updateItemImage(selectedItem);
        updateQuantityLabel(selectedItem);
    }
    // =========================================================================
    // [END] CUSTOM FUNCTIONAL CODE: POPULATE ITEM NAME DROPDOWN HELPER
    // =========================================================================

    // =========================================================================
    // [START] CUSTOM FUNCTIONAL CODE: UPDATE QUANTITY LABEL WITH DB UNIT
    // =========================================================================
    private void updateQuantityLabel(String itemName) {
        String unit = (itemName != null) ? itemUnitMap.get(itemName) : null;
        if (unit != null && !unit.isEmpty()) {
            lblQuantity.setText("Quantity (" + unit + "):");
        } else {
            lblQuantity.setText("Quantity:");
        }
    }
    // =========================================================================
    // [END] CUSTOM FUNCTIONAL CODE: UPDATE QUANTITY LABEL WITH DB UNIT
    // =========================================================================

    // =========================================================================
    // [START] CUSTOM FUNCTIONAL CODE: POST LISTING TO SUPABASE
    // =========================================================================
    private void postListingToSupabase() {
        String listerName = txtFarmerName.getText().trim();
        String itemType = (String) cmbType.getSelectedItem();
        String item = (String) cmbItemName.getSelectedItem();
        String priceText = txtPrice.getText().trim();
        String quantityText = txtQuantity.getText().trim();

        if (listerName.isEmpty() || itemType == null || item == null || priceText.isEmpty() || quantityText.isEmpty()) {
            javax.swing.JOptionPane.showMessageDialog(this,
                    "Please fill in all fields before posting.",
                    "Validation Error", javax.swing.JOptionPane.WARNING_MESSAGE);
            return;
        }

        final double price;
        final double quantity;
        try {
            price = Double.parseDouble(priceText);
            quantity = Double.parseDouble(quantityText);
        } catch (NumberFormatException ex) {
            javax.swing.JOptionPane.showMessageDialog(this,
                    "Price and Quantity must be valid numbers.",
                    "Validation Error", javax.swing.JOptionPane.WARNING_MESSAGE);
            return;
        }

        btnPostToMarket.setEnabled(false);
        new javax.swing.SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                java.net.URL url = new java.net.URL(SUPABASE_URL + "/rest/v1/listings");
                java.net.HttpURLConnection conn = (java.net.HttpURLConnection) url.openConnection();
                conn.setRequestMethod("POST");
                conn.setDoOutput(true);
                conn.setRequestProperty("apikey", SUPABASE_ANON_KEY);
                conn.setRequestProperty("Authorization", "Bearer " + SUPABASE_ANON_KEY);
                conn.setRequestProperty("Content-Type", "application/json");
                conn.setRequestProperty("Prefer", "return=minimal");

                String jsonBody = String.format(java.util.Locale.US,
                        "{\"listerName\":\"%s\",\"itemType\":\"%s\",\"item\":\"%s\",\"price\":%s,\"quantity\":%s}",
                        escapeJson(listerName), escapeJson(itemType), escapeJson(item), price, quantity);

                try (java.io.OutputStream os = conn.getOutputStream()) {
                    os.write(jsonBody.getBytes(java.nio.charset.StandardCharsets.UTF_8));
                }

                int status = conn.getResponseCode();
                if (status < 200 || status >= 300) {
                    throw new RuntimeException("Supabase HTTP error: " + status);
                }
                return null;
            }

            @Override
            protected void done() {
                btnPostToMarket.setEnabled(true);
                try {
                    get();
                    txtFarmerName.setText("");
                    txtPrice.setText("");
                    txtQuantity.setText("");
                    javax.swing.JOptionPane.showMessageDialog(AgriPoolJFrame.this,
                            "Listing posted to market!",
                            "Success", javax.swing.JOptionPane.INFORMATION_MESSAGE);
                } catch (Exception ex) {
                    javax.swing.JOptionPane.showMessageDialog(AgriPoolJFrame.this,
                            "Failed to post listing: " + ex.getMessage(),
                            "Database Error", javax.swing.JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute();
    }

    private String escapeJson(String s) {
        return s.replace("\\", "\\\\").replace("\"", "\\\"");
    }
    // =========================================================================
    // [END] CUSTOM FUNCTIONAL CODE: POST LISTING TO SUPABASE
    // =========================================================================

    // =========================================================================
    // [START] CUSTOM FUNCTIONAL CODE: UPDATE ITEM IMAGE FROM LOCAL FOLDER
    // =========================================================================
    private void updateItemImage(String itemName) {
        String imagePath = "/images/agripool_image.png";
        if (itemName != null) {
            switch (itemName) {
                case "Combine Harvester": imagePath = "/images/Equipment/Combine_Harvester.png"; break;
                case "Power Sprayer": imagePath = "/images/Equipment/Power Sprayer.png"; break;
                case "Rotavator": imagePath = "/images/Equipment/Rotavator.png"; break;
                case "Seed Drill": imagePath = "/images/Equipment/Seed_Drill.png"; break;
                case "Tractor": imagePath = "/images/Equipment/Tractor.png"; break;
                case "Cotton": imagePath = "/images/Seed/Cotton.png"; break;
                case "Maize": imagePath = "/images/Seed/Maize.png"; break;
                case "Paddy": imagePath = "/images/Seed/Paddy.png"; break;
                case "Soybean": imagePath = "/images/Seed/Soyabeans.png"; break;
                case "Wheat": imagePath = "/images/Seed/wheat.png"; break;
                case "Hand Trowel": imagePath = "/images/Tools/Hand_Trowel.png"; break;
                case "Pruning Shears": imagePath = "/images/Tools/Pruning_Shears.png"; break;
                case "Sickle": imagePath = "/images/Tools/Sickle.png"; break;
                case "Soil Moisture Meter": imagePath = "/images/Tools/Soil_Moisture_Meter.png"; break;
                case "Spade / Shovel": imagePath = "/images/Tools/Spade_or_Shovel.png"; break;
                default: imagePath = "/images/agripool_image.png"; break;
            }
        }
        java.net.URL imgUrl = getClass().getResource(imagePath);
        if (imgUrl == null) {
            imgUrl = getClass().getResource("/images/agripool_image.png");
        }
        if (imgUrl != null) {
            javax.swing.ImageIcon rawIcon = new javax.swing.ImageIcon(imgUrl);
            int maxW = 300;
            int maxH = 300;
            int origW = rawIcon.getIconWidth();
            int origH = rawIcon.getIconHeight();
            int newW = maxW;
            int newH = maxH;
            if (origW > 0 && origH > 0) {
                double scale = Math.min((double) maxW / origW, (double) maxH / origH);
                newW = (int) Math.round(origW * scale);
                newH = (int) Math.round(origH * scale);
            }
            java.awt.Image scaledImg = rawIcon.getImage().getScaledInstance(newW, newH, java.awt.Image.SCALE_SMOOTH);
            lblHeroImage.setIcon(new javax.swing.ImageIcon(scaledImg));
        }
    }
    // =========================================================================
    // [END] CUSTOM FUNCTIONAL CODE: UPDATE ITEM IMAGE FROM LOCAL FOLDER
    // =========================================================================

    private void txtQtyDaysActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtQtyDaysActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtQtyDaysActionPerformed

    private void cmbFilterTypeActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbFilterTypeActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_cmbFilterTypeActionPerformed

    private void txtBuyerNameActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtBuyerNameActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtBuyerNameActionPerformed

    private void btnClearActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnClearActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_btnClearActionPerformed

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Windows".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ClassNotFoundException ex) {
            java.util.logging.Logger.getLogger(AgriPoolJFrame.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(AgriPoolJFrame.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(AgriPoolJFrame.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(AgriPoolJFrame.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new AgriPoolJFrame().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnBookPool;
    private javax.swing.JButton btnClear;
    private javax.swing.JButton btnPostToMarket;
    private javax.swing.JButton btnSearch;
    private javax.swing.JComboBox<String> cmbFilterItemName;
    private javax.swing.JComboBox<String> cmbFilterType;
    private javax.swing.JComboBox cmbItemName;
    private javax.swing.JComboBox<String> cmbType;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel lblBuyerName;
    private javax.swing.JLabel lblFarmerName;
    private javax.swing.JLabel lblFilterCategory;
    private javax.swing.JLabel lblHeroImage;
    private javax.swing.JLabel lblItemName;
    private javax.swing.JLabel lblPrice;
    private javax.swing.JLabel lblQtyDays;
    private javax.swing.JLabel lblQuantity;
    private javax.swing.JLabel lblReceiptPreview;
    private javax.swing.JLabel lblType;
    private javax.swing.JPanel pnlBookingCheckout;
    private javax.swing.JPanel pnlMarketplace;
    private javax.swing.JPanel pnlPostListing;
    private javax.swing.JScrollPane scrListings;
    private javax.swing.JScrollPane scrReceiptPreview;
    private javax.swing.JTabbedPane tabMain;
    private javax.swing.JTable tblListings;
    private javax.swing.JTextField txtBuyerName;
    private javax.swing.JTextField txtFarmerName;
    private javax.swing.JTextField txtPrice;
    private javax.swing.JTextField txtQtyDays;
    private javax.swing.JTextField txtQuantity;
    private javax.swing.JTextArea txtReceiptPreview;
    // End of variables declaration//GEN-END:variables
}
