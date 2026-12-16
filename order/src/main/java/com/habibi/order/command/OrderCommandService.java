package com.habibi.order.command;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;

import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestClient;

import com.habibi.order.Entity.Order;
import com.habibi.order.command.repository.OrderCommandRepository;
import com.habibi.order.config.RabbitMQConfig;
import com.habibi.order.event.OrderSyncEvent;
import com.habibi.order.vo.OrderVO;
import com.habibi.order.vo.PelangganVO;
import com.habibi.order.vo.ProdukVO;

@Service
@Transactional("writeTransactionManager")
public class OrderCommandService {

    @Autowired
    private OrderCommandRepository orderCommandRepository;

    @Autowired
    @Qualifier("rabbitTemplate")
    private RabbitTemplate rabbitTemplate;

    @Autowired
    @Qualifier("syncRabbitTemplate")
    private RabbitTemplate syncRabbitTemplate;

    @Value("${service.pelanggan.url:http://localhost:8081}")
    private String pelangganServiceUrl;

    @Value("${service.product.url:http://localhost:8082}")
    private String productServiceUrl;

    private final RestClient restClient;

    public OrderCommandService(RestClient restClient) {
        this.restClient = restClient;
    }

    public OrderVO saveOrder(Order order) {
        order.setId(null);

        PelangganVO pelanggan = getPelanggan(order.getPelanggan_id());
        if (pelanggan == null) {
            throw new RuntimeException("Pelanggan tidak ditemukan");
        }

        ProdukVO produk = getProduk(order.getProduk_id());
        if (produk == null) {
            throw new RuntimeException("Produk tidak ditemukan");
        }

        double total = produk.getHarga() * order.getJumlah();
        order.setTotal(total);

        LocalDate today = LocalDate.now();
        Date date = Date.from(today.atStartOfDay(ZoneId.systemDefault()).toInstant());
        order.setTglTrans(date);

        Order savedOrder = orderCommandRepository.save(order);

        // 1. Publikasikan event sinkronisasi CQRS ke Read-DB (order_sync_queue)
        publishSyncEvent(new OrderSyncEvent(
            OrderSyncEvent.ActionType.CREATE,
            savedOrder.getId(),
            savedOrder.getProduk_id(),
            savedOrder.getPelanggan_id(),
            savedOrder.getTgl_trans(),
            savedOrder.getJumlah(),
            savedOrder.getTotal()
        ));

        OrderVO orderVO = buildOrderVO(savedOrder, pelanggan, produk);

        // 2. Kirim notifikasi email ke pelanggan terdaftar melalui Consumer (antrean_pesanan)
        sendOrderEmailNotification(orderVO, pelanggan, produk);

        return orderVO;
    }

    public Order updateOrder(Long id, Order order) {
        Order existing = orderCommandRepository.findById(id).orElse(null);
        if (existing != null) {
            existing.setProduk_id(order.getProduk_id());
            existing.setPelanggan_id(order.getPelanggan_id());
            existing.setTgl_trans(order.getTgl_trans());
            existing.setJumlah(order.getJumlah());
            existing.setTotal(order.getTotal());
            Order updated = orderCommandRepository.save(existing);

            publishSyncEvent(new OrderSyncEvent(
                OrderSyncEvent.ActionType.UPDATE,
                updated.getId(),
                updated.getProduk_id(),
                updated.getPelanggan_id(),
                updated.getTgl_trans(),
                updated.getJumlah(),
                updated.getTotal()
            ));

            return updated;
        }
        return null;
    }

    public void deleteOrder(Long id) {
        orderCommandRepository.deleteById(id);
        publishSyncEvent(new OrderSyncEvent(
            OrderSyncEvent.ActionType.DELETE,
            id,
            null,
            null,
            null,
            0,
            0.0
        ));
    }

    public PelangganVO getPelanggan(Long id) {
        return restClient.get()
                .uri(pelangganServiceUrl + "/api/pelanggan/" + id)
                .retrieve()
                .body(PelangganVO.class);
    }

    public ProdukVO getProduk(Long id) {
        return restClient.get()
                .uri(productServiceUrl + "/api/produk/" + id)
                .retrieve()
                .body(ProdukVO.class);
    }

    private OrderVO buildOrderVO(Order order, PelangganVO pelanggan, ProdukVO produk) {
        OrderVO orderVO = new OrderVO();
        orderVO.setId(order.getId());
        orderVO.setProdukId(order.getProduk_id());
        orderVO.setPelangganId(order.getPelanggan_id());
        orderVO.setJumlah(order.getJumlah());
        orderVO.setTglTrans(order.getTgl_trans());
        orderVO.setTotal(order.getTotal());
        orderVO.setPelanggan(pelanggan);
        orderVO.setProduk(produk);
        return orderVO;
    }

    private void publishSyncEvent(OrderSyncEvent event) {
        try {
            syncRabbitTemplate.convertAndSend(RabbitMQConfig.SYNC_QUEUE_NAME, event);
            System.out.println("[Order CQRS Write-DB] Kirim event " + event.getAction() + " ID=" + event.getId());
        } catch (Exception e) {
            System.err.println("[Order CQRS Write-DB] Gagal mengirim event sinkronisasi ke RabbitMQ: " + e.getMessage());
        }
    }

    private void sendOrderEmailNotification(OrderVO orderVO, PelangganVO pelanggan, ProdukVO produk) {
        try {
            String pesanDetail = String.format(
                "Pesanan Anda berhasil diproses!\n\n" +
                "Rincian Pesanan:\n" +
                "- ID Pesanan: %d\n" +
                "- Nama Pelanggan: %s\n" +
                "- Email: %s\n" +
                "- No HP: %s\n" +
                "- Alamat Pengiriman: %s\n" +
                "- Produk: %s\n" +
                "- Harga Satuan: Rp %.2f\n" +
                "- Jumlah: %d\n" +
                "- Total Pembayaran: Rp %.2f\n" +
                "- Tanggal Transaksi: %s\n\n" +
                "Terima kasih telah berbelanja!",
                orderVO.getId(),
                pelanggan.getNama(),
                pelanggan.getEmail(),
                pelanggan.getNoHp() != null ? pelanggan.getNoHp() : "-",
                pelanggan.getAlamat() != null ? pelanggan.getAlamat() : "-",
                produk.getNama(),
                produk.getHarga(),
                orderVO.getJumlah(),
                orderVO.getTotal(),
                orderVO.getTglTrans()
            );

            String pesanPayload = String.format(
                "EMAIL_TUJUAN:%s\n" +
                "SUBJEK_PESAN:Konfirmasi Pesanan Baru #%d\n" +
                "---RINCIAN---\n" +
                "%s",
                pelanggan.getEmail() != null ? pelanggan.getEmail().trim() : "",
                orderVO.getId(),
                pesanDetail
            );

            rabbitTemplate.convertAndSend(RabbitMQConfig.QUEUE_NAME, pesanPayload);
            System.out.println("Notifikasi pesanan dikirim ke RabbitMQ untuk email tujuan pelanggan: " + pelanggan.getEmail());
        } catch (Exception e) {
            System.err.println("Gagal mengirim notifikasi email ke RabbitMQ: " + e.getMessage());
        }
    }
}

