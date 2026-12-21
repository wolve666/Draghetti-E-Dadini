package it.draghettiedadini.app;

import android.os.Bundle;
import com.getcapacitor.BridgeActivity;

public class MainActivity extends BridgeActivity {
    @Override
    public void onCreate(Bundle savedInstanceState) {
        registerPlugin(BtSerialPlugin.class); // stampa sulla termica via Bluetooth classico (SPP)
        registerPlugin(UpdaterPlugin.class);  // aggiornamento interno: APK nella cache privata, uno alla volta
        super.onCreate(savedInstanceState);
    }
}
