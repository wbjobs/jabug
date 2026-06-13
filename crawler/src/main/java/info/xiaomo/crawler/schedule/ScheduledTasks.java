package info.xiaomo.crawler.schedule;

import info.xiaomo.core.untils.DownUtil;
import info.xiaomo.crawler.model.ShikigamiModel;
import info.xiaomo.crawler.service.ShikigamaService;
import info.xiaomo.crawler.spider.OnnmyoujiSpider;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import javax.annotation.PreDestroy;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * @author : xiaomo (https://xiaomo.info) (https://github.com/houko)
 * @created : 2016/12/24 15:59
 */
@Component
public class ScheduledTasks {

    private static final Logger LOGGER = LoggerFactory.getLogger(ScheduledTasks.class);

    private final ShikigamaService shikigamaService;

    /**
     * 已下载图片的 URL 集合，避免重复下载
     */
    private final Set<String> downloadedUrls = ConcurrentHashMap.newKeySet();

    /**
     * 单线程调度器，保证图片下载任务不会重叠执行
     */
    private final ScheduledExecutorService imageDownloaderExecutor =
            Executors.newSingleThreadScheduledExecutor(r -> {
                Thread t = new Thread(r, "image-downloader");
                t.setDaemon(true);
                return t;
            });

    @Autowired
    public ScheduledTasks(ShikigamaService shikigamaService) {
        this.shikigamaService = shikigamaService;
    }

    /**
     * 启动后以 60 秒间隔调度图片下载任务（使用 fixedDelay 保证上一次执行完毕后再等待 60 秒才开始下一次）
     */
    @PostConstruct
    public void startImageDownloadTask() {
        imageDownloaderExecutor.scheduleWithFixedDelay(this::downImage, 10, 60, TimeUnit.SECONDS);
    }

    @PreDestroy
    public void shutdown() {
        imageDownloaderExecutor.shutdown();
        try {
            if (!imageDownloaderExecutor.awaitTermination(10, TimeUnit.SECONDS)) {
                imageDownloaderExecutor.shutdownNow();
            }
        } catch (InterruptedException e) {
            imageDownloaderExecutor.shutdownNow();
            Thread.currentThread().interrupt();
        }
    }


    @Scheduled(fixedRate = 1000 * 30)
    public void reportCurrentTime() {
        System.out.println("Scheduling Tasks Examples: The time is now " + dateFormat().format(new Date()));
    }

    //每1分钟执行一次
    @Scheduled(cron = "0 */1 *  * * * ")
    public void reportCurrentByCron() {
        LOGGER.debug("开始执行任务：");
        List<ShikigamiModel> shikigamiModel = OnnmyoujiSpider.getShikigamiModel();
        for (ShikigamiModel model : shikigamiModel) {
            shikigamaService.save(model);
        }
    }

    /**
     * 下载所有式神图片。
     * - 跳过已下载的 URL（通过 downloadedUrls 集合判断）
     * - 每张图单独 try-catch，失败只打日志，不中断批次
     */
    public void downImage() {
        LOGGER.debug("开始执行图片下载任务，已下载数量：{}", downloadedUrls.size());
        List<ShikigamiModel> shikigamiModel;
        try {
            shikigamiModel = shikigamaService.findAll();
        } catch (Exception e) {
            LOGGER.error("查询式神列表失败", e);
            return;
        }

        for (ShikigamiModel aShikigamiModel : shikigamiModel) {
            String url = aShikigamiModel.getImage();
            if (url == null || url.isEmpty()) {
                continue;
            }

            if (downloadedUrls.contains(url)) {
                LOGGER.debug("跳过已下载图片: {}", url);
                continue;
            }

            try {
                DownUtil.download(url, "D:\\yys\\");
                downloadedUrls.add(url);
                LOGGER.debug("下载图片成功: {}", url);
            } catch (Exception e) {
                LOGGER.error("下载图片失败: {}", url, e);
            }
        }
    }


    private SimpleDateFormat dateFormat() {
        return new SimpleDateFormat("HH:mm:ss");
    }

}
