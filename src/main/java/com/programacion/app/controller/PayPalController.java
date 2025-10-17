package com.programacion.app.controller;


import com.fasterxml.jackson.databind.JsonNode;
import com.programacion.app.service.PayPalService;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/paypal")
public class PayPalController {

    private final PayPalService payPalService;

    public PayPalController(PayPalService payPalService) {
        this.payPalService = payPalService;
    }

    @PostMapping("/create-order")
    public String createOrder() throws Exception {
        String token = payPalService.obtenerAccessToken();
        JsonNode order = payPalService.crearOrden(token);

        String orderId = order.get("id").asText();
        String approveUrl = null;
        for (JsonNode link : order.get("links")) {
            if (link.get("rel").asText().equals("approve")) {
                approveUrl = link.get("href").asText();
                break;
            }
        }

        return "Orden creada con ID: " + orderId + "\nAprobar en: " + approveUrl;
    }

    @GetMapping("/success")
    public String success(@RequestParam String token) throws Exception {
        String accessToken = payPalService.obtenerAccessToken();
        JsonNode capture = payPalService.capturarPago(accessToken, token);
        return "Pago completado: " + capture.toPrettyString();
    }

    @GetMapping("/cancel")
    public String cancel() {
        return "Pago cancelado por el usuario.";
    }
}
