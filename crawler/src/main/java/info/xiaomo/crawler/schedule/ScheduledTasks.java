package info.xiaomo.crawler.schedule;

import info.xiaomo.core.untils.DownUtil;
import info.xiaomo.crawler.model.ShikigamiModel;
import info.xiaomo.crawler.service.ShikigamaService;
import info.xiaomo.crawler.spider.OnnmyoujiSpider;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import javax.annotation.PreDestroy;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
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
     * 图片下载目录，来自配置 crawler.image.download-dir，末尾必须带分隔符。
     */
    private final String downloadDir;

    /**
     * 记录已经下载过的图片 url，跳过已下载的，避免每次任务全量重复下载。
     * 下载任务由下面的单线程调度器串行执行，因此这里的访问天然是串行的。
     */
    private final Set<String> downloadedImages = new HashSet<>();

    /**
     * 单线程调度器：保证下载任务串行执行，绝不会出现两次任务并发写同一个目录。
     */
    private final ScheduledExecutorService downloadExecutor = Executors.newSingleThreadScheduledExecutor();

    @Autowired
    public ScheduledTasks(ShikigamaService shikigamaService,
                          @Value("${crawler.image.download-dir:D:/yys/}") String downloadDir) {
        this.shikigamaService = shikigamaService;
        this.downloadDir = downloadDir;
    }

    @PostConstruct
    public void startDownloadTask() {
        // 上一次执行【结束】后再隔 1 秒才开始下一次，单线程串行执行，永不重叠。
        downloadExecutor.scheduleWithFixedDelay(this::downImage, 0, 1, TimeUnit.SECONDS);
    }

    @PreDestroy
    public void stopDownloadTask() {
        downloadExecutor.shutdown();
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

    private void downImage() {
        // 整个批次包一层 try/catch：scheduleWithFixedDelay 一旦任务抛出未捕获异常，
        // 后续调度会被永久取消，这里兜底保证调度持续运行。
        try {
            LOGGER.debug("开始执行下载任务：");
            List<ShikigamiModel> shikigamiModels = shikigamaService.findAll();
            for (ShikigamiModel model : shikigamiModels) {
                String url = model.getImage();
                if (url == null || url.isEmpty()) {
                    continue;
                }
                // 已经下载过的图片直接跳过
                if (downloadedImages.contains(url)) {
                    continue;
                }
                try {
                    DownUtil.download(url, downloadDir);
                    // 仅在下载成功后才标记，失败的图片下次任务会重试
                    downloadedImages.add(url);
                    LOGGER.debug("图片下载成功:{}", url);
                } catch (Exception e) {
                    // 单张图片下载失败不中断整个批次，记录日志后继续下一张
                    LOGGER.error("图片下载失败，跳过该图继续:{}", url, e);
                }
            }
        } catch (Exception e) {
            LOGGER.error("下载任务执行异常", e);
        }
    }


    private SimpleDateFormat dateFormat() {
        return new SimpleDateFormat("HH:mm:ss");
    }

}
