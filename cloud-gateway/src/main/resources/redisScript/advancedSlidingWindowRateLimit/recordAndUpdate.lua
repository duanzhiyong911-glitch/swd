-- KEYS[1] - "recordKey"
-- KEYs[2] - "lastViolationKey"
-- KEYS[3] = "banUntilKey"
-- KEYS[4] = "banLevelKey"
-- ARGV[1] - The current timestamp
-- ARGV[2] - The identifier
-- ARGV[3] - The window size in millis
-- ARGV[4] - The base limit
-- ARGV[5] - The max ban level
-- ARGV[6] - The ban duration in millis (JSON string mapping ban levels to ban duration in millis)

local keysCount = 4
if #KEYS ~= keysCount then
    return redis.error_reply("Expected " .. keysCount .. " key(s), got " .. #KEYS)
end

local argvCount = 6
if #ARGV ~= argvCount then
    return redis.error_reply("Expected " .. argvCount .. " argument(s), got " .. #ARGV)
end

local recordKey = KEYS[1]
local lastViolationKey = KEYS[2]
local banUntilKey = KEYS[3]
local banLevelKey = KEYS[4]
local currentTimeStr = ARGV[1]
local identifier = ARGV[2]
local windowSizeStr = ARGV[3]
local baseLimitStr = ARGV[4]
local maxBanLevelStr = ARGV[5]
local banDurationConfigStr = ARGV[6]

local currentTime = tonumber(currentTimeStr)
if not currentTime or currentTime <= 0 then
    return redis.error_reply("invalid currentTime")
end
local windowSize = tonumber(windowSizeStr)
if not windowSize or windowSize <= 0 then
    return redis.error_reply("invalid windowSize")
end
local baseLimit = tonumber(baseLimitStr)
if not baseLimit or baseLimit <= 0 then
    return redis.error_reply("invalid baseLimit")
end
local maxBanLevel = tonumber(maxBanLevelStr)
if not maxBanLevel or maxBanLevel <= 0 then
    return redis.error_reply("invalid maxBanLevel")
end

redis.call("ZADD", recordKey, currentTime, identifier)
redis.call("EXPIRE", recordKey, windowSize / 1000 * 2)
redis.call("SET", lastViolationKey, currentTime)

local banUntilStr = redis.call("GET", banUntilKey)
if banUntilStr ~= false then
    local banUntil = tonumber(banUntilStr)
    if banUntil ~= false and currentTime < banUntil then
        return redis.status_reply("already banned")
    end
end

redis.call("ZREMRANGEBYSCORE", recordKey, 0, currentTime - windowSize)
local currentCount = redis.call("ZCARD", recordKey)

local banLevelStr = redis.call("GET", banLevelKey)
if not banLevelStr then
    banLevelStr = "0"
end
local banLevel = tonumber(banLevelStr)
if not banLevel or banLevel < 0 then
    banLevel = 0
end

local effectiveLimit = math.max(baseLimit / (banLevel + 1), 1)
if (currentCount >= effectiveLimit) then
    banLevel = math.min(banLevel + 1, maxBanLevel)
    local banDurationConfig = cjson.decode(banDurationConfigStr)
    if type(banDurationConfig) ~= "table" then
        return redis.error_reply("invalid banDurationConfig")
    end
    local banDuration = banDurationConfig[tostring(banLevel)]
    if not banDuration or type(banDuration) ~= "number" then
        return redis.error_reply("invalid banDuration")
    end
    local banUntil = currentTime + banDuration
    redis.call("SET", banUntilKey, string.format("%.0f", banUntil))
    redis.call("SET", banLevelKey, tostring(banLevel))
    return redis.status_reply("banned")
end
return redis.status_reply("recorded")