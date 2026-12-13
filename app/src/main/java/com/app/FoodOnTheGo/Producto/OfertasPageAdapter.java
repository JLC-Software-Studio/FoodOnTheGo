package com.app.FoodOnTheGo.Producto;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.viewpager.widget.PagerAdapter;

import com.app.FoodOnTheGo.R;
import java.util.List;

/**
 * Clase para el adaptador del ViewPager de ofertas.
 *
 * @author Jose Luis Cabañas Cabañas
 * @since {version 1.1}
 * @date {05-12-2024}
 * PROYECTO - DAM - 2024/2025
 */
public class OfertasPageAdapter extends PagerAdapter {

        private Context context;
        private List<Articulo> articulos;
        /*
         * Constructor de la clase.
         */
        public OfertasPageAdapter(Context context, List<Articulo> articulos) {
            this.context = context;
            this.articulos = articulos;
        }
        /*
         * Método para obtener la cantidad de elementos en el ViewPager.
         */
        @Override
        public int getCount() {
            return articulos.size();
        }
        /*
         * Método para verificar si un objeto es una vista.
         */
        @Override
        public boolean isViewFromObject(@NonNull View view, @NonNull Object object) {
            return view == object;
        }
        /*
         * Método para crear una vista para un elemento del ViewPager.
         */
        @NonNull
        @Override
        public Object instantiateItem(@NonNull ViewGroup container, int position) {
            LayoutInflater inflater = (LayoutInflater) context.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
            View view = inflater.inflate(R.layout.elemento_oferta, container, false);

            ImageView imageView = view.findViewById(R.id.imageViewOferta);
            TextView textViewNombre = view.findViewById(R.id.editTextNombre);
            TextView textViewDescripcion = view.findViewById(R.id.editTextDescripcion);
            TextView textViewPrecio = view.findViewById(R.id.editTextPrecio);

            Articulo articulo = articulos.get(position);

            imageView.setImageResource(articulo.getImagen());
            textViewNombre.setText(articulo.getNombre());
            textViewDescripcion.setText(articulo.getDescripcion());
            textViewPrecio.setText(String.format("%.2f€", articulo.getPrecio()));

            container.addView(view);
            return view;
        }
        /*
         * Método para destruir una vista del ViewPager.
         */
        @Override
        public void destroyItem(@NonNull ViewGroup container, int position, @NonNull Object object) {
            container.removeView((View) object);
        }
    }
