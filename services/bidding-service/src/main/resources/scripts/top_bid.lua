-- KEYS[1] = top bid key
-- ARGV[1] = amount (number string)
-- Returns 1 if updated, 0 if rejected
local current = redis.call('GET', KEYS[1])
if (not current) or (tonumber(ARGV[1]) > tonumber(current)) then
  redis.call('SET', KEYS[1], ARGV[1], 'PX', 1800000)
  return 1
end
return 0

