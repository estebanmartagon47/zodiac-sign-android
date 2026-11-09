package com.esteban.myzodiac;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.CalendarView;
import android.widget.EditText;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.snackbar.Snackbar;

import java.time.LocalDate;
import java.time.Period;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;

public class MainActivity extends AppCompatActivity {

    // CONSTANTE con el formato de la fecha: día/mes/año (dd/MM/uuuu).
    // STRICT = modo estricto: rechaza fechas imposibles como el 31/02/2000.
    private static final DateTimeFormatter FORMATO_FECHA =
            DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);

    // ATRIBUTOS: los controles del layout
    private EditText etFecha;
    private CalendarView calendario;
    private Button btnCalcular;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);   // Android elige layout o layout-land
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Enlazamos cada atributo con su control del XML por su id
        etFecha = findViewById(R.id.etFecha);
        calendario = findViewById(R.id.calendario);
        btnCalcular = findViewById(R.id.btnCalcular);

        // El calendario no deja elegir días posteriores a hoy
        calendario.setMaxDate(System.currentTimeMillis());

        // LISTENER del calendario (con una lambda): se ejecuta al tocar un día
        // y escribe esa fecha en el cuadro de texto
        calendario.setOnDateChangeListener((vista, anio, mes, dia) -> {
            // OJO: en CalendarView los meses van de 0 (enero) a 11 (diciembre), por eso + 1
            LocalDate fecha = LocalDate.of(anio, mes + 1, dia);
            etFecha.setText(fecha.format(FORMATO_FECHA));   // "10/12/1990"
        });

        // LISTENER del botón Calcular: al pulsarlo, salimos con return
        btnCalcular.setOnClickListener(v -> calcular());
    }

    // Valida la fecha y, si es correcta, abre la segunda pantalla con los datos
    private void calcular() {
        String texto = etFecha.getText().toString().trim();

        // 1. ¿Está vacío? → notificación de error y salimos del método
        if (texto.isEmpty()) {
            mostrarError(R.string.error_vacia);
            return;
        }

        // 2. ¿Tiene el formato correcto? LocalDate.parse convierte el texto en una fecha.
        //    Si no puede, LANZA UNA EXCEPCIÓN (un error) que capturamos con try/catch.
        LocalDate nacimiento;
        try {
            nacimiento = LocalDate.parse(texto, FORMATO_FECHA);
        } catch (DateTimeParseException e) {
            mostrarError(R.string.error_formato);
            return;
        }

        // 3. ¿Es posterior a hoy? (alguien podría escribir una fecha futura a mano)
        LocalDate hoy = LocalDate.now();
        if (nacimiento.isAfter(hoy)) {
            mostrarError(R.string.error_futura);
            return;
        }

        // 4. Fecha correcta: calculamos la edad y el signo
        //    Period.between = tiempo entre dos fechas; getYears() = años cumplidos
        int edad = Period.between(nacimiento, hoy).getYears();
        int signo = calcularSigno(nacimiento.getDayOfMonth(), nacimiento.getMonthValue());

        // 5. INTENT EXPLÍCITO: "quiero abrir ResultadoActivity".
        //    putExtra añade los datos como pares clave-valor (los "extras").
        Intent intent = new Intent(this, ResultadoActivity.class);
        intent.putExtra(ResultadoActivity.EXTRA_EDAD, edad);
        intent.putExtra(ResultadoActivity.EXTRA_SIGNO, signo);
        startActivity(intent);   // Android abre la segunda pantalla
    }

    // Muestra la NOTIFICACIÓN DE ERROR: un Snackbar rojo en la parte de abajo.
    // idMensaje = el id del texto de strings.xml que queremos mostrar.
    private void mostrarError(int idMensaje) {
        Snackbar aviso = Snackbar.make(findViewById(R.id.main), idMensaje, Snackbar.LENGTH_LONG);
        aviso.setBackgroundTint(ContextCompat.getColor(this, R.color.error));      // fondo rojo
        aviso.setTextColor(ContextCompat.getColor(this, R.color.texto_boton));     // texto blanco
        aviso.show();
    }

    // Devuelve la POSICIÓN del signo en el array "signos" de strings.xml:
    // 0 = Aries, 1 = Tauro... 11 = Piscis
    private int calcularSigno(int dia, int mes) {
        if ((mes == 3 && dia >= 21) || (mes == 4 && dia <= 19)) return 0;   // Aries
        if ((mes == 4 && dia >= 20) || (mes == 5 && dia <= 20)) return 1;   // Tauro
        if ((mes == 5 && dia >= 21) || (mes == 6 && dia <= 20)) return 2;   // Géminis
        if ((mes == 6 && dia >= 21) || (mes == 7 && dia <= 22)) return 3;   // Cáncer
        if ((mes == 7 && dia >= 23) || (mes == 8 && dia <= 22)) return 4;   // Leo
        if ((mes == 8 && dia >= 23) || (mes == 9 && dia <= 22)) return 5;   // Virgo
        if ((mes == 9 && dia >= 23) || (mes == 10 && dia <= 22)) return 6;  // Libra
        if ((mes == 10 && dia >= 23) || (mes == 11 && dia <= 21)) return 7; // Escorpio
        if ((mes == 11 && dia >= 22) || (mes == 12 && dia <= 21)) return 8; // Sagitario
        if ((mes == 12 && dia >= 22) || (mes == 1 && dia <= 19)) return 9;  // Capricornio
        if ((mes == 1 && dia >= 20) || (mes == 2 && dia <= 18)) return 10;  // Acuario
        return 11;                                                         // Piscis (19/02 al 20/03)
    }
}