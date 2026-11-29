package androidx.appcompat.widget.torneodeportivo.controller;

import android.Manifest;
import android.app.AlarmManager;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.util.Log;
import androidx.appcompat.widget.torneodeportivo.R;
import androidx.appcompat.widget.torneodeportivo.model.BaseDeDatos;
import androidx.appcompat.widget.torneodeportivo.model.Partido;
import androidx.appcompat.widget.torneodeportivo.view.DetallePartidoActivity;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.concurrent.Executors;

public class RecordatorioPartido extends BroadcastReceiver {
    private static final String CANAL = "partidos";
    private static final String AVISO = "torneo.AVISO_PARTIDO";
    private static final String PARTIDO = "partido";
    private static final String INICIO = "inicio";
    private static final long ANTICIPACION = Duration.ofHours(2).toMillis();

    public static boolean permitido(Context context) {
        return (Build.VERSION.SDK_INT < 33 || context.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)
                == PackageManager.PERMISSION_GRANTED)
                && context.getSystemService(NotificationManager.class).areNotificationsEnabled();
    }

    public static void restaurar(Context context) {
        for (Partido partido : BaseDeDatos.getInstance(context).partidoDao().pendientesDeAviso()) {
            sincronizar(context, partido.getId());
        }
    }

    public static synchronized void sincronizar(Context context, int id) {
        try {
            Partido partido = BaseDeDatos.getInstance(context).partidoDao().buscarPorId(id);
            Intent intent = new Intent(context, RecordatorioPartido.class).setAction(AVISO).putExtra(PARTIDO, id);
            AlarmManager alarmas = context.getSystemService(AlarmManager.class);
            if (partido == null || !Boolean.TRUE.equals(partido.avisoEnviado) || partido.finalizado()) {
                context.getSystemService(NotificationManager.class).cancel(id);
            }
            PendingIntent anterior = PendingIntent.getBroadcast(context, id, intent,
                    PendingIntent.FLAG_NO_CREATE | PendingIntent.FLAG_IMMUTABLE);
            if (anterior != null) {
                alarmas.cancel(anterior);
                anterior.cancel();
            }
            if (!pendiente(partido) || !permitido(context)) {
                return;
            }
            long inicio = inicio(partido);
            long ahora = System.currentTimeMillis();
            if (inicio <= ahora) {
                return;
            }
            if (inicio - ANTICIPACION <= ahora) {
                avisar(context, id, inicio);
                return;
            }
            intent.putExtra(INICIO, inicio);
            PendingIntent operacion = PendingIntent.getBroadcast(context, id, intent,
                    PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
            alarmas.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, inicio - ANTICIPACION, operacion);
        } catch (RuntimeException e) {
            Log.e(CANAL, "No se pudo actualizar el recordatorio", e);
        }
    }

    private static boolean pendiente(Partido partido) {
        return partido != null && "Programado".equals(partido.getEstado()) && !Boolean.TRUE.equals(partido.avisoEnviado);
    }

    private static long inicio(Partido partido) {
        return LocalDateTime.parse(partido.getFecha() + "T" + partido.getHora())
                .atZone(ZoneId.systemDefault()).toInstant().toEpochMilli();
    }

    private static synchronized void avisar(Context context, int id, long inicioEsperado) {
        BaseDeDatos db = BaseDeDatos.getInstance(context);
        db.runInTransaction(() -> {
            Partido partido = db.partidoDao().buscarPorId(id);
            if (!permitido(context) || !pendiente(partido) || inicio(partido) != inicioEsperado
                    || inicioEsperado <= System.currentTimeMillis()) {
                return;
            }
            NotificationManager manager = context.getSystemService(NotificationManager.class);
            manager.createNotificationChannel(new NotificationChannel(CANAL, "Próximos partidos",
                    NotificationManager.IMPORTANCE_DEFAULT));
            Intent abrir = new Intent(context, DetallePartidoActivity.class)
                    .putExtra(DetallePartidoActivity.EXTRA_PARTIDO, id);
            PendingIntent contenido = PendingIntent.getActivity(context, id, abrir,
                    PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
            manager.notify(id, new Notification.Builder(context, CANAL)
                    .setSmallIcon(R.drawable.trofeo)
                    .setContentTitle(new PartidoController(context).encuentro(partido))
                    .setContentText("Próximo partido · " + partido.getFecha() + " " + partido.getHora())
                    .setContentIntent(contenido)
                    .setAutoCancel(true)
                    .build());
            partido.avisoEnviado = true;
            db.partidoDao().actualizar(partido);
        });
    }

    @Override
    public void onReceive(Context context, Intent intent) {
        PendingResult resultado = goAsync();
        var executor = Executors.newSingleThreadExecutor();
        executor.execute(() -> {
            try {
                if (AVISO.equals(intent.getAction())) {
                    avisar(context, intent.getIntExtra(PARTIDO, 0), intent.getLongExtra(INICIO, 0));
                } else {
                    restaurar(context);
                }
            } catch (RuntimeException e) {
                Log.e(CANAL, "Error al procesar recordatorios", e);
            } finally {
                resultado.finish();
            }
        });
        executor.shutdown();
    }
}
