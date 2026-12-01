package pe.confluencia.dxnbody.data.seed

import pe.confluencia.dxnbody.data.local.InstitutionalEntity

/**
 * Textos institucionales iniciales. Son EDITABLES desde el panel administrativo.
 * Solo se incluyen datos ampliamente conocidos; el resto queda marcado para completar
 * con información oficial y actualizada de DXN.
 */
object InstitutionalSeed {
    const val SECTION_DXN = "dxn"
    const val SECTION_CONFLUENCIA = "confluencia"

    val all = listOf(
        InstitutionalEntity(
            "dxn_history", SECTION_DXN, "Historia de la empresa",
            "DXN fue fundada en 1993 en Malasia por el Dr. Lim Siow Jin. Desde sus inicios se ha especializado en el cultivo y procesamiento del hongo Ganoderma y en la comercialización de sus productos mediante un modelo de venta directa, con presencia en numerosos países.\n\n[Administrador: completar o actualizar con la reseña histórica oficial de DXN.]",
            0,
        ),
        InstitutionalEntity(
            "dxn_philosophy", SECTION_DXN, "Filosofía de la organización",
            "El lema institucional de DXN es «One World One Market» (Un mundo, un mercado).\n\n[Administrador: incorporar la misión, visión y valores oficiales publicados por DXN.]",
            1,
        ),
        InstitutionalEntity(
            "dxn_ganoderma", SECTION_DXN, "Sobre el Ganoderma",
            "Ganoderma lucidum, conocido también como reishi o lingzhi, es un hongo que se ha utilizado tradicionalmente en países de Asia desde hace siglos. Según la información corporativa de DXN, la empresa cultiva y procesa Ganoderma como ingrediente de muchos de sus productos.\n\nImportante: el uso tradicional de un ingrediente no equivale a una evidencia científica de efectos terapéuticos. Los productos DXN no son medicamentos y no sustituyen ningún tratamiento médico.",
            2,
        ),
        InstitutionalEntity(
            "dxn_lines", SECTION_DXN, "Línea de productos",
            "El portafolio de DXN incluye, entre otras, estas líneas:\n• Suplementos alimenticios.\n• Bebidas (cafés y otras bebidas instantáneas).\n• Productos de cuidado personal.\n\nConsulta el Catálogo DXN de esta aplicación para ver la ficha de cada producto disponible.",
            3,
        ),
        InstitutionalEntity(
            "dxn_institutional", SECTION_DXN, "Información institucional",
            "[Administrador: completar con los datos oficiales de DXN en Perú: razón social, dirección, canales oficiales de atención y página web.]",
            4,
        ),
        InstitutionalEntity(
            "dxn_business", SECTION_DXN, "Conoce el modelo de negocio",
            "DXN trabaja con un modelo de venta directa (marketing de redes). Si deseas conocer el plan de negocio oficial, un asesor de Confluencia de Liderazgo puede explicártelo de forma personalizada.\n\nLos resultados de cualquier actividad comercial dependen del esfuerzo y las circunstancias de cada persona; no existen ingresos garantizados.",
            5,
        ),
        InstitutionalEntity(
            "conf_leader", SECTION_CONFLUENCIA, "Liderazgo",
            "Impulsado por la líder YURIKO RIVAS CUBA.\nDXN PICHANAKI.",
            0,
        ),
        InstitutionalEntity(
            "conf_message", SECTION_CONFLUENCIA, "Nuestro mensaje",
            "El conocimiento transforma vidas. Cuando aprendemos a conocer nuestro cuerpo, comprendemos mejor la importancia de cuidar nuestra salud y construir hábitos de bienestar.",
            1,
        ),
        InstitutionalEntity(
            "conf_about", SECTION_CONFLUENCIA, "¿Quiénes somos?",
            "Confluencia de Liderazgo es una comunidad de emprendedores DXN comprometida con la educación en bienestar, el desarrollo personal y el liderazgo con propósito.\n\n[Administrador: personalizar este texto.]",
            2,
        ),
    )
}
