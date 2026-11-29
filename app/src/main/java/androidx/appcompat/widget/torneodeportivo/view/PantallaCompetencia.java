package androidx.appcompat.widget.torneodeportivo.view;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.graphics.Typeface;
import android.util.Log;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.Executors;
import java.util.function.Consumer;

abstract class PantallaCompetencia extends AppCompatActivity {
    private final java.util.concurrent.ExecutorService io = Executors.newSingleThreadExecutor();

    protected void ajustarBarras(View vista) {
        WindowCompat.enableEdgeToEdge(getWindow());
        ViewCompat.setOnApplyWindowInsetsListener(vista, (v, insets) -> {
            var barras = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(barras.left, barras.top, barras.right, barras.bottom);
            return insets;
        });
    }

    protected LinearLayout iniciar(String titulo) {
        ScrollView scroll = new ScrollView(this);
        LinearLayout contenido = new LinearLayout(this);
        contenido.setOrientation(LinearLayout.VERTICAL);
        int margen = (int) (20 * getResources().getDisplayMetrics().density);
        contenido.setPadding(margen, margen, margen, margen);
        scroll.setFillViewport(true);
        scroll.addView(contenido);
        setContentView(scroll);
        ajustarBarras(scroll);
        TextView encabezado = texto(contenido, titulo);
        encabezado.setTextSize(25);
        encabezado.setTypeface(null, Typeface.BOLD);
        return contenido;
    }

    protected TextView texto(LinearLayout contenedor, String valor) {
        TextView vista = new TextView(this);
        vista.setText(valor);
        vista.setTextSize(16);
        vista.setPadding(0, 8, 0, 8);
        contenedor.addView(vista);
        return vista;
    }

    protected Button boton(LinearLayout contenedor, String titulo, Runnable accion) {
        Button vista = new Button(this);
        vista.setAllCaps(false);
        vista.setText(titulo);
        vista.setOnClickListener(v -> accion.run());
        contenedor.addView(vista);
        return vista;
    }

    protected void mensaje(String valor) {
        Toast.makeText(this, valor, Toast.LENGTH_LONG).show();
    }

    protected <T> void opciones(Spinner vista, List<T> elementos) {
        ArrayAdapter<T> adaptador = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, elementos);
        adaptador.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        vista.setAdapter(adaptador);
    }

    protected void seleccionarFecha(LocalDate fecha, Consumer<LocalDate> seleccion) {
        LocalDate inicial = fecha == null ? LocalDate.now() : fecha;
        new DatePickerDialog(this, (v, a, m, d) -> seleccion.accept(LocalDate.of(a, m + 1, d)),
                inicial.getYear(), inicial.getMonthValue() - 1, inicial.getDayOfMonth()).show();
    }

    protected void seleccionarHora(LocalTime hora, Consumer<LocalTime> seleccion) {
        LocalTime inicial = hora == null ? LocalTime.now() : hora;
        new TimePickerDialog(this, (v, h, m) -> seleccion.accept(LocalTime.of(h, m)),
                inicial.getHour(), inicial.getMinute(), true).show();
    }

    protected <T> void ejecutar(Callable<T> tarea, Consumer<T> alTerminar, Runnable alFallar) {
        io.execute(() -> {
            try {
                T valor = tarea.call();
                runOnUiThread(() -> {
                    if (!isFinishing() && !isDestroyed()) alTerminar.accept(valor);
                });
            } catch (Exception e) {
                Log.e(getClass().getSimpleName(), "Error de la operación", e);
                runOnUiThread(() -> {
                    if (!isFinishing() && !isDestroyed()) {
                        mensaje("No se pudo completar la operación");
                        alFallar.run();
                    }
                });
            }
        });
    }

    protected <T> void ejecutar(Callable<T> tarea, Consumer<T> alTerminar) {
        ejecutar(tarea, alTerminar, () -> {});
    }

    @Override
    protected void onDestroy() {
        io.shutdown();
        super.onDestroy();
    }
}
