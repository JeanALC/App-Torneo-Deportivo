package androidx.appcompat.widget.torneodeportivo;

import android.content.Context;
import android.graphics.Color;
import android.util.TypedValue;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import androidx.core.content.ContextCompat;

public class AdapterJugador extends ArrayAdapter<String> {
    private final int colorNormal;

    public AdapterJugador(Context context, String[] posiciones) {
        super(context, android.R.layout.simple_spinner_item, posiciones);
        setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);

        TypedValue out = new TypedValue();
        context.getTheme().resolveAttribute(android.R.attr.textColorPrimary, out, true);
        colorNormal = ContextCompat.getColor(context, out.resourceId);
    }

    @Override
    public boolean isEnabled(int position) {
        return position != 0;
    }

    @Override
    public View getDropDownView(int position, View convertView, ViewGroup parent) {
        TextView tv = (TextView) super.getDropDownView(position, convertView, parent);
        tv.setTextColor(position == 0 ? Color.GRAY : colorNormal);
        return tv;
    }
}