-- читает build.settings или metadata.lua плагина без доступа к io/os
local mode, path = ...
local env = { pairs = pairs, ipairs = ipairs, string = string, table = table, math = math,
              tostring = tostring, tonumber = tonumber, type = type }
local chunk, err = loadfile(path)
if not chunk then io.stderr:write(err) os.exit(1) end
setfenv(chunk, env)
local ok, result = pcall(chunk)
if not ok then io.stderr:write(tostring(result)) os.exit(1) end

-- весь settings в виде, который разбирает приложение (длины строк в байтах)
local function dump(value, seen)
  local kind = type(value)
  if kind == "string" then io.write("S", #value, ":", value)
  elseif kind == "number" then
    local text = string.format("%.17g", value)
    io.write("N", #text, ":", text)
  elseif kind == "boolean" then io.write(value and "B1" or "B0")
  elseif kind == "table" and not seen[value] then
    seen[value] = true
    io.write("T")
    for k, v in pairs(value) do
      if type(k) == "string" or type(k) == "number" then dump(k, seen) dump(v, seen) end
    end
    io.write("E")
    seen[value] = nil
  else io.write("X") end
end

if mode == "dump" then
  local known = { pairs = 1, ipairs = 1, string = 1, table = 1, math = 1,
                  tostring = 1, tonumber = 1, type = 1, settings = 1 }
  local extra = false
  for k in pairs(env) do if not known[k] then extra = true end end
  io.write("SOLARM1\n", extra and "1" or "0")
  dump(env.settings or {}, {})
  os.exit(0)
end

local function permissions(list)
  if type(list) ~= "table" then return end
  for _, p in ipairs(list) do
    if type(p) == "string" then print("U\t" .. p) end
  end
end

if mode == "metadata" then
  local m = ((result or env.metadata or {}).plugin or {}).manifest or {}
  permissions(m.usesPermissions)
  if m.applicationChildElements and #m.applicationChildElements > 0 then print("W\tmanifest") end
end
