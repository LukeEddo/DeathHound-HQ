void workTools() {

        currentPage = "WORK TOOLS";
        pageLayout("WORK TOOLS & QUICK ACCESS");

        content.addView(heading("EMPLOYEE BARCODE", 21));

        Bitmap barcode =
            loadImage("deathhound_employee_barcode.png");

        if (barcode != null) {

            ImageView picture = new ImageView(this);
            picture.setImageBitmap(barcode);
            picture.setAdjustViewBounds(true);
            picture.setScaleType(ImageView.ScaleType.FIT_CENTER);
            picture.setBackgroundColor(Color.WHITE);
            picture.setPadding(
                dp(12), dp(20), dp(12), dp(20));

            LinearLayout.LayoutParams p =
                new LinearLayout.LayoutParams(-1, -2);
            p.setMargins(0, dp(20), 0, dp(20));
            content.addView(picture, p);

        } else {
            content.addView(text(
                "Barcode image not found", 18, red));
        }

        content.addView(text(
            "NEXT3PL EMPLOYEE ACCESS\nScanner verification pending",
            15, Color.LTGRAY));

        space(content, 18);

        LinearLayout accessRow = new LinearLayout(this);
        accessRow.setOrientation(LinearLayout.HORIZONTAL);
        accessRow.setGravity(Gravity.CENTER);

        String[] sites = {"MINTO", "INGLEBURN"};

        for (String site : sites) {

            TextView card = heading(site, 14);
            card.setPadding(
                dp(8), dp(15), dp(8), dp(15));
            card.setBackground(
                background(panel, red, 10));

            LinearLayout.LayoutParams p =
                new LinearLayout.LayoutParams(0, -2, 1);
            p.setMargins(dp(4), 0, dp(4), 0);

            accessRow.addView(card, p);

            card.setOnClickListener(v -> {
                String type = site.equals("MINTO")
                    ? "MIFARE Classic 1K"
                    : "MIFARE DESFire EV3";

                new android.app.AlertDialog.Builder(this)
                    .setTitle(site + " ACCESS CARD")
                    .setMessage(
                        "Card type: " + type +
                        "\n\nMobile door access requires " +
                        "authorised credentials from " +
                        "the workplace access system.")
                    .setPositiveButton("OK", null)
                    .show();
            });
        }

        content.addView(accessRow);

        space(content, 24);

        button("BACK TO HOME", this::home);

        space(content, 18);
    }
