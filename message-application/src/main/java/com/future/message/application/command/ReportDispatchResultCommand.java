package com.future.message.application.command;

public class ReportDispatchResultCommand {
    private final Long campaignId;
    private final int shardNo;
    private final long successCount;
    private final long failureCount;
    private final boolean taskSuccess;
    private final String failureReason;

    public ReportDispatchResultCommand(Long campaignId, int shardNo, long successCount, long failureCount,
                                       boolean taskSuccess, String failureReason) {
        this.campaignId = campaignId;
        this.shardNo = shardNo;
        this.successCount = successCount;
        this.failureCount = failureCount;
        this.taskSuccess = taskSuccess;
        this.failureReason = failureReason;
    }

    public Long getCampaignId() {
        return campaignId;
    }

    public int getShardNo() {
        return shardNo;
    }

    public long getSuccessCount() {
        return successCount;
    }

    public long getFailureCount() {
        return failureCount;
    }

    public boolean isTaskSuccess() {
        return taskSuccess;
    }

    public String getFailureReason() {
        return failureReason;
    }
}
