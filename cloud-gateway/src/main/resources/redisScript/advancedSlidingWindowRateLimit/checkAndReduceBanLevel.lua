-- KEYS[1] = "banLevelKey"
-- KEYS[2] = "lastViolationKey"
-- ARGV[1] = observationPeriodConfig (JSON string mapping ban levels to observation periods in millis)
-- ARGV[2] = maxObservationPeriod (in millis)
-- ARGV[3] = currentTime (in millis)

local keysCount = 2
if #KEYS ~= keysCount then
    return redis.error_reply("Expected " .. keysCount .. " key(s), got " .. #KEYS)
end

local argvCount = 3
if #ARGV ~= argvCount then
    return redis.error_reply("Expected " .. argvCount .. " argument(s), got " .. #ARGV)
end

local banLevelKey = KEYS[1]
local lastViolationKey = KEYS[2]
local observationPeriodConfigStr = ARGV[1]
local maxObservationPeriodStr = ARGV[2]
local currentTimeStr = ARGV[3]

local banLevelStr = redis.call("GET", banLevelKey)
if not banLevelStr then
    return redis.status_reply("banLevel not set")
end
local banLevel = tonumber(banLevelStr)
if not banLevel or banLevel < 0 then
    return redis.error_reply("invalid banLevel")
end
if banLevel == 0 then
    return redis.status_reply("minimum banLevel")
end

local lastViolationStr = redis.call("GET", lastViolationKey)
if not lastViolationStr then
    return redis.error_reply("lastViolation not set")
end
local lastViolation = tonumber(lastViolationStr)
if not lastViolation then
    return redis.error_reply("invalid lastViolation")
end

local observationPeriodConfig = cjson.decode(observationPeriodConfigStr)
if type(observationPeriodConfig) ~= "table" then
    return redis.error_reply("invalid observationPeriodConfig")
end
local observationPeriod = observationPeriodConfig[tostring(banLevel)]
if not observationPeriod or type(observationPeriod) ~= "number" then
    observationPeriod = tonumber(maxObservationPeriodStr)
end
if not observationPeriod then
    return redis.error_reply("invalid observationPeriod")
end

local currentTime = tonumber(currentTimeStr)
if not currentTime then
    return redis.error_reply("invalid currentTime")
end

if (currentTime - lastViolation > observationPeriod) then
    banLevel = math.max(0, banLevel - 1)
    redis.call("SET", banLevelKey, tostring(banLevel))
    return redis.status_reply("banLevel reduced to " .. tostring(banLevel))
end
return redis.status_reply("banLevel remains at " .. tostring(banLevel))