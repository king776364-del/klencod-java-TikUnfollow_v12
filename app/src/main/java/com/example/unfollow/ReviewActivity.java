package com.example.unfollow;

import android.app.Activity;
import android.os.Bundle;
import android.widget.*;
import java.util.*;

public class ReviewActivity extends Activity {
    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL);
        l.setPadding(24, 80, 24, 24);
        TextView t = new TextView(this);
        t.setTextSize(17);
        t.setText("المؤشَّر ✓ ستُلغى متابعته. أزل العلامة عمّن تريد إبقاءه. العدد: " + UnfollowService.found.size());
        ListView list = new ListView(this);
        list.setChoiceMode(ListView.CHOICE_MODE_MULTIPLE);
        List<String> names = new ArrayList<>(UnfollowService.found);
        list.setAdapter(new ArrayAdapter<String>(this, android.R.layout.simple_list_item_multiple_choice, names) {
            @Override public android.view.View getView(int i, android.view.View old, android.view.ViewGroup parent) {
                CheckedTextView v = (CheckedTextView) super.getView(i, old, parent);
                android.graphics.Bitmap photo = UnfollowService.photos.get(names.get(i));
                android.graphics.drawable.Drawable d = photo == null ? null
                        : new android.graphics.drawable.BitmapDrawable(getResources(), photo);
                if (d != null) d.setBounds(0, 0, 120, 120);
                v.setCompoundDrawablesRelative(d, null, null, null);
                v.setCompoundDrawablePadding(24);
                v.setPadding(8, 12, 8, 12);
                return v;
            }
        });
        for (int i = 0; i < names.size(); i++) list.setItemChecked(i, true);
        Button all = new Button(this);
        all.setText("تحديد / إلغاء تحديد الكل");
        all.setOnClickListener(v -> {
            boolean on = list.getCheckedItemCount() < names.size();
            for (int i = 0; i < names.size(); i++) list.setItemChecked(i, on);
        });
        CheckBox keep = new CheckBox(this);
        keep.setText("لا تُلغِ الأصدقاء (" + UnfollowService.friends.size() + ")");
        keep.setOnCheckedChangeListener((c, on) -> {
            for (int i = 0; i < names.size(); i++)
                if (UnfollowService.friends.contains(names.get(i))) list.setItemChecked(i, !on);
        });
        keep.setChecked(true);
        all.setOnClickListener(v -> {
            boolean on = list.getCheckedItemCount() == 0;
            for (int i = 0; i < names.size(); i++)
                list.setItemChecked(i, on && !(keep.isChecked() && UnfollowService.friends.contains(names.get(i))));
        });
        EditText limit = new EditText(this);
        limit.setHint("كم شخص تريد إلغاءه؟ (فارغ = كل المحدد)");
        limit.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
        limit.setFilters(new android.text.InputFilter[]{new android.text.InputFilter.LengthFilter(4)});
        Button ok = new Button(this);
        ok.setText("موافق");
        ok.setOnClickListener(v -> {
            UnfollowService.selected.clear();
            String text = limit.getText().toString();
            int max = text.isEmpty() ? Integer.MAX_VALUE : Integer.parseInt(text);
            for (int i = 0; i < names.size(); i++)
                if (list.isItemChecked(i) && UnfollowService.selected.size() < max
                        && !(keep.isChecked() && UnfollowService.friends.contains(names.get(i)))) UnfollowService.selected.add(names.get(i));
            Toast.makeText(this, "ارجع لتيك توك، اصعد لأول القائمة، ثم اضغط (نفّذ)", Toast.LENGTH_LONG).show();
            finish();
        });
        l.addView(t);
        l.addView(keep);
        l.addView(limit);
        l.addView(all);
        l.addView(list, new LinearLayout.LayoutParams(-1, 0, 1));
        l.addView(ok);
        setContentView(l);
    }
}
