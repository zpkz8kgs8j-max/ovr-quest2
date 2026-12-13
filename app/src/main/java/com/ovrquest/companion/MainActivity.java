package com.ovrquest.companion;

import android.app.Activity;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.graphics.Typeface;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainActivity extends Activity {
    private EditText hostInput;
    private EditText portInput;
    private EditText messageInput;
    private EditText parameterInput;
    private TextView status;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final ExecutorService oscExecutor = Executors.newSingleThreadExecutor();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        ScrollView scroll = new ScrollView(this);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(28, 28, 28, 28);
        root.setBackgroundColor(0xFF17131F);
        scroll.addView(root);

        TextView title = new TextView(this);
        title.setText("OVR QUEST");
        title.setTextColor(0xFFFFFFFF);
        title.setTextSize(28);
        title.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        root.addView(title);

        TextView subtitle = new TextView(this);
        subtitle.setText("Contrôles OSC pour VRChat — Quest autonome");
        subtitle.setTextColor(0xFFBFB4CC);
        subtitle.setTextSize(14);
        addSpace(root, 6);
        root.addView(subtitle);

        addSection(root, "Connexion OSC");
        hostInput = addInput(root, "Adresse IP de VRChat", "127.0.0.1");
        portInput = addInput(root, "Port entrant VRChat", "9000");

        Button test = addButton(root, "Tester la connexion OSC");
        test.setOnClickListener(v -> sendOsc("/chatbox/input", "OVR Quest : OSC connecté", true, true));

        addSection(root, "Déplacement du joueur");
        TextView info = new TextView(this);
        info.setText("Ces commandes utilisent l'API Input officielle de VRChat. Déplace les curseurs pour avancer/reculer et aller à gauche/droite. Remets-les au centre pour t'arrêter.");
        info.setTextColor(0xFFD8CDE0);
        info.setTextSize(13);
        root.addView(info);

        addAxisControl(root, "Avant / arrière", "/input/Vertical");
        addAxisControl(root, "Gauche / droite", "/input/Horizontal");

        TextView padLabel = new TextView(this);
        padLabel.setText("Ou maintiens une direction :");
        padLabel.setTextColor(0xFFE2B8FF);
        padLabel.setTextSize(14);
        addSpace(root, 8);
        root.addView(padLabel);

        LinearLayout dpad = new LinearLayout(this);
        dpad.setOrientation(LinearLayout.VERTICAL);
        dpad.setGravity(Gravity.CENTER);
        addHoldButton(dpad, "AVANCER", "/input/MoveForward");
        LinearLayout middle = new LinearLayout(this);
        middle.setOrientation(LinearLayout.HORIZONTAL);
        middle.setGravity(Gravity.CENTER);
        addHoldButton(middle, "GAUCHE", "/input/MoveLeft");
        addHoldButton(middle, "RECULER", "/input/MoveBackward");
        addHoldButton(middle, "DROITE", "/input/MoveRight");
        dpad.addView(middle);
        root.addView(dpad);

        Button jump = addButton(root, "Sauter");
        jump.setOnClickListener(v -> {
            sendOsc("/input/Jump", true);
            handler.postDelayed(() -> sendOsc("/input/Jump", false), 140);
        });

        Button run = addButton(root, "Maintenir pour courir");
        run.setOnTouchListener((v, event) -> handleHold(event, "/input/Run"));

        Button stop = addButton(root, "ARRÊT — remettre les axes à zéro");
        stop.setOnClickListener(v -> {
            sendOsc("/input/Vertical", 0.0f);
            sendOsc("/input/Horizontal", 0.0f);
            setStatus("Axes remis à zéro.");
        });

        addSection(root, "Chatbox VRChat");
        messageInput = addInput(root, "Message à afficher dans la chatbox", "Salut !");
        Button sendMessage = addButton(root, "Envoyer dans la chatbox");
        sendMessage.setOnClickListener(v -> {
            String message = messageInput.getText().toString();
            if (message.trim().isEmpty()) setStatus("Écris un message avant de l'envoyer.");
            else sendOsc("/chatbox/input", message, true, true);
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
        status.setText("Prêt. Active OSC dans VRChat.");
        root.addView(status);

        TextView warning = new TextView(this);
        warning.setTextColor(0xFFFFD28A);
        warning.setTextSize(12);
        warning.setText("Le déplacement OSC simule les commandes de déplacement normales de VRChat. Il ne modifie pas directement le playspace physique ni la hauteur du suivi VR. Teste d'abord à faible vitesse.");
        addSpace(root, 12);
        root.addView(warning);

        setContentView(scroll);
    }

    private void addAxisControl(LinearLayout root, String label, String address) {
        TextView title = new TextView(this);
        title.setText(label + "  (−1 ← 0 → +1)");
        title.setTextColor(0xFFFFFFFF);
        title.setTextSize(15);
        addSpace(root, 8);
        root.addView(title);

        SeekBar seek = new SeekBar(this);
        seek.setMax(200);
        seek.setProgress(100);
        seek.setProgressTintList(android.content.res.ColorStateList.valueOf(0xFFB58AD4));
        seek.setThumbTintList(android.content.res.ColorStateList.valueOf(0xFFE2B8FF));
        root.addView(seek, new LinearLayout.LayoutParams(-1, -2));
        seek.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar bar, int progress, boolean fromUser) {
                if (fromUser) sendOsc(address, (progress - 100) / 100.0f);
            }
            @Override public void onStartTrackingTouch(SeekBar bar) { }
            @Override public void onStopTrackingTouch(SeekBar bar) {
                bar.setProgress(100);
                sendOsc(address, 0.0f);
            }
        });
    }

    private void addHoldButton(LinearLayout parent, String label, String address) {
        Button button = new Button(this);
        button.setText(label);
        button.setOnTouchListener((v, event) -> handleHold(event, address));
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(0, -2, 1);
        params.setMargins(2, 2, 2, 2);
        parent.addView(button, params);
    }

    private boolean handleHold(MotionEvent event, String address) {
        if (event.getAction() == MotionEvent.ACTION_DOWN) {
            sendOsc(address, true);
            return true;
        }
        if (event.getAction() == MotionEvent.ACTION_UP || event.getAction() == MotionEvent.ACTION_CANCEL) {
            sendOsc(address, false);
            return true;
        }
        return true;
    }

    private void addSection(LinearLayout root, String text) {
        addSpace(root, 20);
        TextView label = new TextView(this);
        label.setText(text);
        label.setTextColor(0xFFE2B8FF);
        label.setTextSize(18);
        label.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        root.addView(label);
        addSpace(root, 6);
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

        oscExecutor.execute(() -> {
            try (DatagramSocket socket = new DatagramSocket()) {
                byte[] data = encodeOsc(address, value, notify, keyboard);
                InetAddress destination = InetAddress.getByName(host);
                socket.send(new DatagramPacket(data, data.length, destination, port));
                runOnUiThread(() -> setStatus("Envoyé : " + address));
            } catch (Exception e) {
                runOnUiThread(() -> setStatus("Échec d'envoi : " + e.getMessage()));
            }
        });
    }

    private byte[] encodeOsc(String address, Object value, boolean notify, boolean keyboard) throws Exception {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        DataOutputStream out = new DataOutputStream(bytes);
        writeOscString(out, address);

        if (value instanceof String) {
            writeOscString(out, ",s" + (notify ? "T" : "") + (keyboard ? "T" : ""));
            writeOscString(out, (String) value);
        } else if (value instanceof Boolean) {
            writeOscString(out, (Boolean) value ? ",T" : ",F");
        } else if (value instanceof Float) {
            writeOscString(out, ",f");
            out.writeFloat((Float) value);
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

    @Override
    protected void onDestroy() {
        super.onDestroy();
        oscExecutor.shutdownNow();
    }
}
