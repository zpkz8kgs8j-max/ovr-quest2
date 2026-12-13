package com.ovrquest.companion;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Typeface;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.nio.charset.StandardCharsets;

public class MainActivity extends Activity {
    private EditText hostInput;
    private EditText portInput;
    private EditText messageInput;
    private EditText parameterInput;
    private TextView status;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        ScrollView scroll = new ScrollView(this);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(28, 32, 28, 32);
        root.setBackgroundColor(0xFF17131F);
        scroll.addView(root);

        TextView title = new TextView(this);
        title.setText("OVR QUEST");
        title.setTextColor(0xFFFFFFFF);
        title.setTextSize(28);
        title.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        root.addView(title);

        TextView subtitle = new TextView(this);
        subtitle.setText("Compagnon OSC expérimental pour VRChat");
        subtitle.setTextColor(0xFFBFB4CC);
        subtitle.setTextSize(14);
        addSpace(root, 8);
        root.addView(subtitle);

        addSection(root, "Connexion OSC");
        hostInput = addInput(root, "Adresse IP (Quest : 127.0.0.1)", "127.0.0.1");
        portInput = addInput(root, "Port entrant VRChat", "9000");

        Button test = addButton(root, "Tester la connexion OSC");
        test.setOnClickListener(v -> sendOsc("/chatbox/input", "OVR Quest : test OSC", true, true));

        addSection(root, "Chatbox VRChat");
        messageInput = addInput(root, "Message à afficher dans la chatbox", "Salut !");
        Button sendMessage = addButton(root, "Envoyer dans la chatbox");
        sendMessage.setOnClickListener(v -> {
            String message = messageInput.getText().toString();
            if (message.trim().isEmpty()) {
                setStatus("Écris un message avant de l'envoyer.");
            } else {
                sendOsc("/chatbox/input", message, true, true);
            }
        });

        addSection(root, "Paramètre d'avatar");
        parameterInput = addInput(root, "Nom exact du paramètre OSC", "Example");
        Button on = addButton(root, "Envoyer TRUE");
        on.setOnClickListener(v -> sendOsc("/avatar/parameters/" + parameterInput.getText().toString().trim(), true));
        Button off = addButton(root, "Envoyer FALSE");
        off.setOnClickListener(v -> sendOsc("/avatar/parameters/" + parameterInput.getText().toString().trim(), false));

        addSpace(root, 16);
        status = new TextView(this);
        status.setTextColor(0xFFFFFFFF);
        status.setTextSize(14);
        status.setText("Prêt. Vérifie que OSC est activé dans VRChat.");
        root.addView(status);

        TextView warning = new TextView(this);
        warning.setTextColor(0xFFFFD28A);
        warning.setTextSize(12);
        warning.setText("Prototype : l'envoi local via 127.0.0.1 doit être validé sur Quest 2. Si VRChat n'écoute pas sur cette adresse, utilise l'adresse IP du casque. Cette application ne contrôle pas le playspace, la gravité ou la téléportation.");
        addSpace(root, 12);
        root.addView(warning);

        setContentView(scroll);
    }

    private void addSection(LinearLayout root, String text) {
        addSpace(root, 24);
        TextView label = new TextView(this);
        label.setText(text);
        label.setTextColor(0xFFE2B8FF);
        label.setTextSize(18);
        label.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        root.addView(label);
        addSpace(root, 8);
    }

    private EditText addInput(LinearLayout root, String hint, String value) {
        EditText input = new EditText(this);
        input.setSingleLine(true);
        input.setText(value);
        input.setHint(hint);
        input.setTextColor(0xFFFFFFFF);
        input.setHintTextColor(0xFFBFB4CC);
        input.setBackgroundTintList(android.content.res.ColorStateList.valueOf(0xFFB58AD4));
        root.addView(input, new LinearLayout.LayoutParams(-1, -2));
        return input;
    }

    private Button addButton(LinearLayout root, String text) {
        Button button = new Button(this);
        button.setText(text);
        root.addView(button, new LinearLayout.LayoutParams(-1, -2));
        return button;
    }

    private void addSpace(LinearLayout root, int height) {
        View space = new View(this);
        root.addView(space, new LinearLayout.LayoutParams(1, height));
    }

    private void sendOsc(String address, Object value) {
        sendOsc(address, value, false, false);
    }

    private void sendOsc(String address, String value, boolean notify, boolean keyboard) {
        sendOsc(address, (Object) value, notify, keyboard);
    }

    private void sendOsc(String address, Object value, boolean notify, boolean keyboard) {
        String host = hostInput.getText().toString().trim();
        int port;
        try {
            port = Integer.parseInt(portInput.getText().toString().trim());
            if (port < 1 || port > 65535) throw new NumberFormatException();
        } catch (NumberFormatException e) {
            setStatus("Port invalide.");
            return;
        }
        if (host.isEmpty() || address.isEmpty() || address.contains(" ")) {
            setStatus("Adresse ou commande OSC invalide.");
            return;
        }

        new Thread(() -> {
            try (DatagramSocket socket = new DatagramSocket()) {
                byte[] data = encodeOsc(address, value, notify, keyboard);
                InetAddress destination = InetAddress.getByName(host);
                socket.send(new DatagramPacket(data, data.length, destination, port));
                runOnUiThread(() -> setStatus("Paquet envoyé vers " + host + ":" + port + " — " + address));
            } catch (Exception e) {
                runOnUiThread(() -> setStatus("Échec d'envoi : " + e.getMessage()));
            }
        }).start();
    }

    private byte[] encodeOsc(String address, Object value, boolean notify, boolean keyboard) throws Exception {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        DataOutputStream out = new DataOutputStream(bytes);
        writeOscString(out, address);

        if (value instanceof String) {
            writeOscString(out, ",s" + (notify ? "T" : "") + (keyboard ? "T" : ""));
            writeOscString(out, (String) value);
            // OSC boolean values are encoded in the type tag (T/F), with no payload bytes.
        } else if (value instanceof Boolean) {
            writeOscString(out, (Boolean) value ? ",T" : ",F");
        } else {
            throw new IllegalArgumentException("Type OSC non pris en charge");
        }
        return bytes.toByteArray();
    }

    private void writeOscString(DataOutputStream out, String value) throws Exception {
        byte[] raw = value.getBytes(StandardCharsets.UTF_8);
        out.write(raw);
        out.writeByte(0);
        int padding = (4 - ((raw.length + 1) % 4)) % 4;
        for (int i = 0; i < padding; i++) out.writeByte(0);
    }

    private void setStatus(String text) {
        if (status != null) status.setText(text);
        else Toast.makeText(this, text, Toast.LENGTH_SHORT).show();
    }
}
