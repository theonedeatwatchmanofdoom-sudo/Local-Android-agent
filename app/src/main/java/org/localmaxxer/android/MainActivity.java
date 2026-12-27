package org.localmaxxer.android;

import android.app.*;
import android.os.*;
import android.content.*;
import android.speech.*;
import android.speech.tts.TextToSpeech;
import android.view.*;
import android.view.inputmethod.InputMethodManager;
import android.widget.*;
import org.json.*;
import java.net.*;
import java.io.*;
import java.util.*;

public class MainActivity extends Activity {
    private LinearLayout messages;
    private EditText prompt;
    private TextView status;
    private TextToSpeech tts;
    private String endpoint, model;
    private final ArrayList<String> history = new ArrayList<>();

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        endpoint = getPreferences(0).getString("endpoint", "http://10.0.2.2:11434");
        model = getPreferences(0).getString("model", "qwen2.5:3b");
        tts = new TextToSpeech(this, result -> {});
        buildUi();
        addMessage("LocalMaxxer Android", "Android companion ready. Connect to an Ollama-compatible server on your network to chat. This starter does not bundle a large language model.");
    }

    private TextView text(String value, int size) {
        TextView v = new TextView(this); v.setText(value); v.setTextSize(size); v.setTextColor(0xffeeeeee); v.setPadding(14,10,14,10); return v;
    }
    private Button button(String label) { Button b = new Button(this); b.setText(label); return b; }

    private void buildUi() {
        LinearLayout root = new LinearLayout(this); root.setOrientation(1); root.setPadding(12,18,12,12); root.setBackgroundColor(0xff10141c);
        TextView title = text("LOCALMAXXER  /  ANDROID", 20); root.addView(title);
        status = text("Offline • endpoint: " + endpoint, 12); root.addView(status);
        LinearLayout bar = new LinearLayout(this);
        Button settings = button("Server"); settings.setOnClickListener(v -> serverDialog()); bar.addView(settings);
        Button access = button("Phone access"); access.setOnClickListener(v -> startActivity(new Intent(android.provider.Settings.ACTION_ACCESSIBILITY_SETTINGS))); bar.addView(access);
        Button train = button("Train"); train.setOnClickListener(v -> trainDialog()); bar.addView(train);
        root.addView(bar);
        ScrollView scroll = new ScrollView(this); messages = new LinearLayout(this); messages.setOrientation(1); scroll.addView(messages);
        root.addView(scroll, new LinearLayout.LayoutParams(-1,0,1));
        LinearLayout composer = new LinearLayout(this);
        prompt = new EditText(this); prompt.setSingleLine(false); prompt.setMinLines(1); prompt.setMaxLines(4); prompt.setHint("Message LocalMaxxer…"); prompt.setTextColor(0xffeeeeee); prompt.setHintTextColor(0xff8993a4); composer.addView(prompt,new LinearLayout.LayoutParams(0,-2,1));
        Button send = button("Send"); send.setOnClickListener(v -> sendMessage()); composer.addView(send);
        Button mic = button("🎙"); mic.setOnClickListener(v -> voiceInput()); composer.addView(mic);
        root.addView(composer);
        setContentView(root);
    }

    private void addMessage(String who, String body) {
        TextView v = text(who + "\n" + body, 15); v.setBackgroundColor(who.equals("You") ? 0xff26364b : 0xff1c2532);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1,-2); lp.setMargins(0,8,0,8); messages.addView(v,lp);
    }

    private void sendMessage() {
        String q = prompt.getText().toString().trim(); if(q.isEmpty()) return;
        prompt.setText(""); addMessage("You",q); history.add(q);
        status.setText("Thinking…");
        new Thread(() -> {
            String answer;
            try {
                URL url = new URL(endpoint.replaceAll("/+$","") + "/api/chat");
                HttpURLConnection c = (HttpURLConnection)url.openConnection(); c.setRequestMethod("POST"); c.setConnectTimeout(10000); c.setReadTimeout(120000); c.setDoOutput(true); c.setRequestProperty("Content-Type","application/json");
                JSONObject msg = new JSONObject(); msg.put("role","user"); msg.put("content",q);
                JSONArray msgs = new JSONArray(); msgs.put(msg);
                JSONObject payload = new JSONObject(); payload.put("model",model); payload.put("messages",msgs); payload.put("stream",false);
                try(OutputStream os=c.getOutputStream()){os.write(payload.toString().getBytes("UTF-8"));}
                String raw; try(InputStream in=c.getInputStream(); ByteArrayOutputStream out=new ByteArrayOutputStream()){byte[] buf=new byte[4096]; int n; while((n=in.read(buf))>0)out.write(buf,0,n); raw=out.toString("UTF-8");}
                answer = new JSONObject(raw).getJSONObject("message").optString("content","(empty response)");
                c.disconnect();
            } catch(Exception e) { answer = "Could not reach the model server. Check the server address, Wi-Fi and model name. Details: " + e.getMessage(); }
            final String result=answer;
            runOnUiThread(() -> { addMessage("LocalMaxxer",result); status.setText("Ready • " + endpoint); });
        }).start();
    }

    private void serverDialog() {
        LinearLayout box = new LinearLayout(this); box.setOrientation(1);
        EditText url = new EditText(this); url.setSingleLine(); url.setHint("http://192.168.1.10:11434"); url.setText(endpoint); box.addView(url);
        EditText name = new EditText(this); name.setSingleLine(); name.setHint("Ollama model name"); name.setText(model); box.addView(name);
        new AlertDialog.Builder(this).setTitle("Connect model server").setMessage("Use an Ollama-compatible endpoint on your own network. The model runs on that device, not inside this APK.")
          .setView(box).setPositiveButton("Save",(d,w)->{endpoint=url.getText().toString().trim();model=name.getText().toString().trim();getPreferences(0).edit().putString("endpoint",endpoint).putString("model",model).apply();status.setText("Server saved • "+endpoint);})
          .setNegativeButton("Cancel",null).show();
    }

    private void trainDialog() {
        EditText task = new EditText(this); task.setHint("Example: When I say focus, open my study app.");
        new AlertDialog.Builder(this).setTitle("Teach a routine").setMessage("Save a personal instruction for future reference. This starter stores notes; it does not yet execute learned routines.")
          .setView(task).setPositiveButton("Save",(d,w)->{String s=task.getText().toString().trim();if(!s.isEmpty()){getPreferences(0).edit().putString("routine_"+System.currentTimeMillis(),s).apply();addMessage("Training note","Saved: "+s);}})
          .setNegativeButton("Cancel",null).show();
    }

    private void voiceInput() {
        if(checkSelfPermission("android.permission.RECORD_AUDIO") != android.content.pm.PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{"android.permission.RECORD_AUDIO"},7); return;
        }
        try {
            Intent i=new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH); i.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL,RecognizerIntent.LANGUAGE_MODEL_FREE_FORM); i.putExtra(RecognizerIntent.EXTRA_PROMPT,"Speak to LocalMaxxer");
            startActivityForResult(i,8);
        } catch(Exception e) { addMessage("Voice","Speech recognition is unavailable on this device."); }
    }
    @Override protected void onActivityResult(int request,int result,Intent data) {
        super.onActivityResult(request,result,data);
        if(request==8 && result==RESULT_OK && data!=null){ArrayList<String> r=data.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS);if(r!=null&&!r.isEmpty()){prompt.setText(r.get(0));sendMessage();}}
    }
    @Override public void onDestroy(){if(tts!=null)tts.shutdown();super.onDestroy();}
}
