package com.borjamonteagudo.lorien.cliente.ui.categorias

import cliente.shared.generated.resources.*
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.StringResource

/**
 * Imagen de galeria  de los talleres
 */
data class ImagenGaleria(val clave: String, val nombre: StringResource, val imagen: DrawableResource)

/**
 * Lista de las 10 imágenes predefinidas en la galería
 */
val galeriaTalleres = listOf(
    ImagenGaleria("crochet", Res.string.galeria_crochet, Res.drawable.galeria_crochet),
    ImagenGaleria("cabazas_tea", Res.string.galeria_cabazas_tea, Res.drawable.galeria_cabazas_tea),
    ImagenGaleria("libretas", Res.string.galeria_libretas, Res.drawable.galeria_libretas),
    ImagenGaleria("tecedeiras", Res.string.galeria_tecedeiras, Res.drawable.galeria_tecedeiras),
    ImagenGaleria("bordado", Res.string.galeria_bordado, Res.drawable.galeria_bordado),
    ImagenGaleria("encadernacion", Res.string.galeria_encadernacion, Res.drawable.galeria_encadernacion),
    ImagenGaleria("punto", Res.string.galeria_punto, Res.drawable.galeria_punto),
    ImagenGaleria("macrame", Res.string.galeria_macrame, Res.drawable.galeria_macrame),
    ImagenGaleria("costura", Res.string.galeria_costura, Res.drawable.galeria_costura),
    ImagenGaleria("caligrafia", Res.string.galeria_caligrafia, Res.drawable.galeria_caligrafia),
)

/**
 * Convierte la clave que guarda la categoría ("crochet") en su foto
 * Si la clave es null o no está en la galería, devuelve null
 */
fun imagenDeGaleria(clave: String?): DrawableResource? {
    return galeriaTalleres.find { it.clave == clave }?.imagen
}