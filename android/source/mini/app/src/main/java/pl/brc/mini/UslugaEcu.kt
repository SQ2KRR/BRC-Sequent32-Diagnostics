package pl.brc.mini
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.bluetooth.BluetoothDevice
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import android.os.Handler
import android.os.Looper
import android.os.PowerManager
import android.annotation.SuppressLint

/** Usługa aktywnej sesji Bluetooth. Bez restartu po zabiciu procesu. */
class UslugaEcu:Service(){
    companion object{
        const val URZADZENIE="urzadzenie"
        private const val STOP="pl.brc.mini.ZAKONCZ"
        private const val KANAL="sesja_ecu"
        private const val POWIADOMIENIE=32
    }
    private val zegar=Handler(Looper.getMainLooper())
    private var blokada:PowerManager.WakeLock?=null
    private var proby=0
    private var zakonczono=false
    override fun onBind(intent:Intent?):IBinder?=null
    @SuppressLint("WakelockTimeout")
    @Suppress("DEPRECATION")
    override fun onStartCommand(intent:Intent?,flags:Int,startId:Int):Int{
        if(intent?.action==STOP){
            zakonczono=true;zegar.removeCallbacksAndMessages(null);StanSesji.zakoncz("Rozłączono")
            stopSelf();return START_NOT_STICKY
        }
        if(StanSesji.aktywna)return START_NOT_STICKY
        val d=intent?.getParcelableExtra<BluetoothDevice>(URZADZENIE)
        if(d==null){stopSelf();return START_NOT_STICKY}
        try{
            val j=Jezyk.z_kodu(getSharedPreferences("EkranMini",MODE_PRIVATE).getString("jezyk",null))
            val nm=getSystemService(NotificationManager::class.java)
            nm.createNotificationChannel(NotificationChannel(KANAL,"BRC Android 32",NotificationManager.IMPORTANCE_LOW))
            val otworz=PendingIntent.getActivity(this,0,Intent(this,EkranMini::class.java).addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP),PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
            val zakoncz=PendingIntent.getService(this,1,Intent(this,UslugaEcu::class.java).setAction(STOP),PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
            val n=Notification.Builder(this,KANAL).setSmallIcon(android.R.drawable.stat_sys_data_bluetooth)
                .setContentTitle("BRC Android 32").setContentText(j.tekst("Aktywna sesja Bluetooth"))
                .setContentIntent(otworz).setOngoing(true).setOnlyAlertOnce(true)
                .addAction(Notification.Action.Builder(null,j.tekst("Zakończ sesję"),zakoncz).build()).build()
            if(Build.VERSION.SDK_INT>=29)startForeground(POWIADOMIENIE,n,ServiceInfo.FOREGROUND_SERVICE_TYPE_CONNECTED_DEVICE)
            else startForeground(POWIADOMIENIE,n)
            zakonczono=false;proby=0
            blokada=getSystemService(PowerManager::class.java).newWakeLock(PowerManager.PARTIAL_WAKE_LOCK,"BRCAndroid32:Sesja").apply{setReferenceCounted(false);acquire()}
            rozpocznij(d,false)
        }catch(e:Exception){
            StanSesji.zakoncz("Nie udało się połączyć");stopSelf()
        }
        return START_NOT_STICKY
    }
    private fun rozpocznij(d:BluetoothDevice,wznowienie:Boolean){
        if(zakonczono)return
        try{
            StanSesji.rozpocznij(this,d,wznowienie){byly,blad->
                if(!zakonczono&&PolitykaWznowienia.ponow(proby,byly,wznowienie,blad)){
                    proby++;StanSesji.oczekuj_na_wznowienie()
                    zegar.postDelayed({rozpocznij(d,true)},PolitykaWznowienia.PRZERWA_MS)
                }else stopSelf()
            }
        }catch(e:Exception){StanSesji.zakoncz("Nie udało się połączyć");stopSelf()}
    }
    override fun onDestroy(){
        zakonczono=true;zegar.removeCallbacksAndMessages(null)
        if(StanSesji.aktywna)StanSesji.zakoncz("Rozłączono")
        blokada?.let{if(it.isHeld)it.release()};blokada=null
        stopForeground(STOP_FOREGROUND_REMOVE)
        super.onDestroy()
    }
}
