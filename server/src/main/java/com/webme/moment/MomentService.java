package com.webme.moment;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;

@Service
public class MomentService {
    private final MomentRepository momentRepo;
    private final MomentLikeRepository likeRepo;
    private final MomentCommentRepository commentRepo;
    public MomentService(MomentRepository m, MomentLikeRepository l, MomentCommentRepository c) { momentRepo=m; likeRepo=l; commentRepo=c; }
    public Moment createMoment(Long userId, String content, String imagesJson, String privacy) {
        Moment m = new Moment(); m.setUserId(userId); m.setContent(content); m.setImages(imagesJson); m.setPrivacy(privacy);
        return momentRepo.save(m);
    }
    public List<Moment> getFeed(Long userId, int limit) {
        return momentRepo.findAll(PageRequest.of(0, limit, Sort.by(Sort.Direction.DESC, "createdAt"))).getContent();
    }
    public void deleteMoment(Long momentId, Long userId) {
        Moment m = momentRepo.findById(momentId).orElseThrow();
        if (!m.getUserId().equals(userId)) throw new IllegalStateException("Not your moment");
        momentRepo.delete(m);
    }
    @Transactional
    public boolean toggleLike(Long momentId, Long userId) {
        Optional<MomentLike> existing = likeRepo.findByMomentIdAndUserId(momentId, userId);
        if (existing.isPresent()) { likeRepo.delete(existing.get()); return false; }
        MomentLike like = new MomentLike(); like.setMomentId(momentId); like.setUserId(userId);
        likeRepo.save(like); return true;
    }
    public MomentComment addComment(Long momentId, Long userId, String content, Long replyToId) {
        MomentComment c = new MomentComment(); c.setMomentId(momentId); c.setUserId(userId); c.setContent(content);
        if (replyToId != null) c.setReplyToCommentId(replyToId);
        return commentRepo.save(c);
    }
    public List<MomentComment> getComments(Long momentId) { return commentRepo.findByMomentId(momentId); }
    public long getLikeCount(Long momentId) { return likeRepo.countByMomentId(momentId); }
    public boolean isLiked(Long momentId, Long userId) { return likeRepo.existsByMomentIdAndUserId(momentId, userId); }
    public long getCommentCount(Long momentId) { return commentRepo.countByMomentId(momentId); }
}
