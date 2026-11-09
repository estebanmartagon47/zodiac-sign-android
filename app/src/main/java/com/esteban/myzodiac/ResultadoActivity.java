package com.esteban.myzodiac;

import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class ResultadoActivity extends AppCompatActivity {

    // CONSTANTES con las CLAVES de los extras. Son public para que MainActivity
    // use exactamente las mismas al hacer putExtra (así no hay errores de escritura).
    public static final String EXTRA_EDAD = "edad";
    public static final String EXTRA_SIGNO = "signo";

    // ARRAY con las 12 imágenes vectoriales, en el MISMO ORDEN que el array "signos"
    // de strings.xml: la posición 0 es Aries y la 11 es Piscis.
    private static final int[] IMAGENES_SIGNOS = {
            R.drawable.ic_aries, R.drawable.ic_tauro, R.drawable.ic_geminis,
            R.drawable.ic_cancer, R.drawable.ic_leo, R.drawable.ic_virgo,
            R.drawable.ic_libra, R.drawable.ic_escorpio, R.drawable.ic_sagitario,
            R.drawable.ic_capricornio, R.drawable.ic_acuario, R.drawable.ic_piscis
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_resultado);   // Android elige layout o layout-land
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // VARIABLES LOCALES: aquí no hacen falta atributos porque
        // los controles solo se usan dentro de onCreate
        TextView tvEdad = findViewById(R.id.tvEdad);
        TextView tvSigno = findViewById(R.id.tvSigno);
        ImageView ivSigno = findViewById(R.id.ivSigno);
        Button btnVolver = findViewById(R.id.btnVolver);

        // Recogemos los EXTRAS del Intent que abrió esta pantalla.
        // El segundo argumento (0) es el valor por defecto si el extra no existiera.
        int edad = getIntent().getIntExtra(EXTRA_EDAD, 0);
        int signo = getIntent().getIntExtra(EXTRA_SIGNO, 0);

        // Nombre del signo: el elemento "signo" del array de strings.xml (6 → "Libra")
        String nombreSigno = getResources().getStringArray(R.array.signos)[signo];

        // "Tienes 25 años": getQuantityString elige la frase del plural según la edad
        // (primer edad = para elegir la frase, segundo edad = para rellenar el hueco %1$d)
        tvEdad.setText(getResources().getQuantityString(R.plurals.texto_edad, edad, edad));

        // "Eres Libra" (el estilo Titulo.Signo lo muestra en mayúsculas)
        tvSigno.setText(getString(R.string.texto_signo, nombreSigno));

        // La imagen vectorial del signo y su descripción para el lector de pantalla
        ivSigno.setImageResource(IMAGENES_SIGNOS[signo]);
        ivSigno.setContentDescription(getString(R.string.descripcion_signo, nombreSigno));

        // Botón VOLVER: finish() cierra esta Activity y Android vuelve a la anterior
        btnVolver.setOnClickListener(v -> finish());
    }
}