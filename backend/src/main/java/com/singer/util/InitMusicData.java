package com.singer.util;

import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.singer.entity.Singer;
import com.singer.mapper.SingerMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/**
 * 初始化歌手音乐数据
 */
@Component
public class InitMusicData implements CommandLineRunner {
    
    @Autowired
    private SingerMapper singerMapper;
    
    @Override
    public void run(String... args) {
        // 检查是否需要初始化
        Singer firstSinger = singerMapper.selectById(1L);
        if (firstSinger != null && firstSinger.getPhoto() != null) {
            System.out.println("✅ 歌手音乐数据已存在，跳过初始化");
            return;
        }
        
        System.out.println("========================================");
        System.out.println("  开始初始化歌手音乐数据");
        System.out.println("========================================");
        
        // 周杰伦
        updateSingerMusic("周杰伦", 
            "/uploads/singers/周杰伦.svg",
            "https://music.163.com/#/artist?id=6452",
            "6452",
            "[{\"name\":\"周杰伦的床边故事\",\"year\":2016},{\"name\":\"哎呦不错哦\",\"year\":2014},{\"name\":\"魔杰座\",\"year\":2008}]",
            "[{\"name\":\"告白气球\",\"album\":\"周杰伦的床边故事\"},{\"name\":\"等你下课\",\"album\":\"周杰伦的床边故事\"},{\"name\":\"稻香\",\"album\":\"魔杰座\"}]"
        );
        
        // 李荣浩
        updateSingerMusic("李荣浩",
            "/uploads/singers/李荣浩.svg",
            "https://music.163.com/#/artist?id=5771",
            "5771",
            "[{\"name\":\"耳朵\",\"year\":2020},{\"name\":\"有理想\",\"year\":2016},{\"name\":\"李荣浩\",\"year\":2013}]",
            "[{\"name\":\"麻雀\",\"album\":\"耳朵\"},{\"name\":\"年少有为\",\"album\":\"耳朵\"},{\"name\":\"李白\",\"album\":\"模特\"}]"
        );
        
        // 张学友
        updateSingerMusic("张学友",
            "/uploads/singers/张学友.svg",
            "https://music.163.com/#/artist?id=2116",
            "2116",
            "[{\"name\":\"吻别\",\"year\":1993},{\"name\":\"祝福\",\"year\":1995},{\"name\":\"忘记你我做不到\",\"year\":1996}]",
            "[{\"name\":\"吻别\",\"album\":\"吻别\"},{\"name\":\"一路上有你\",\"album\":\"祝福\"},{\"name\":\"她来听我的演唱会\",\"album\":\"学友热\"}]"
        );
        
        System.out.println("========================================");
        System.out.println("  ✅ 歌手音乐数据初始化完成！");
        System.out.println("========================================");
    }
    
    private void updateSingerMusic(String name, String photo, String neteaseUrl, 
                                   String neteaseId, String albums, String songs) {
        LambdaUpdateWrapper<Singer> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(Singer::getName, name)
               .set(Singer::getPhoto, photo)
               .set(Singer::getNeteaseUrl, neteaseUrl)
               .set(Singer::getNeteaseId, neteaseId)
               .set(Singer::getAlbums, albums)
               .set(Singer::getSongs, songs);
        
        singerMapper.update(null, wrapper);
        System.out.println("✅ " + name + " - 更新成功");
    }
}

