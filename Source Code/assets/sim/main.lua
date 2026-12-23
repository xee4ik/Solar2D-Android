-- Раннер симулятора Solar-Mide. Запускает проект из его папки, показывает консоль.
local realPrint = print
local newImageRect = display.newImageRect
local pathForFile = system.pathForFile
local Docs, Res = system.DocumentsDirectory, system.ResourceDirectory
local ru = system.getPreference("locale", "language") == "ru"
local function T(r, e) return ru and r or e end

local sim = require("plugin.simulator")
sim.init()

local function addLog(text, kind) sim.log(tostring(text), kind or "print") end

print = function(...)
	local parts = {}
	for i = 1, select("#", ...) do parts[i] = tostring((select(i, ...))) end
	local line = table.concat(parts, "\t")
	realPrint(line)
	addLog(line, "print")
end

Runtime:addEventListener("unhandledError", function(event)
	local text = tostring(event.errorMessage)
	if event.stackTrace and event.stackTrace ~= "" then text = text .. "\n" .. event.stackTrace end
	addLog(text, "error")
	return true
end)

-- «назад» закрывает панель консоли
Runtime:addEventListener("key", function(event)
	if event.keyName == "back" and sim.isOpen() then
		if event.phase == "up" then sim.collapse() end
		return true
	end
	return false
end)

-- ===== запуск проекта =====
local PREFIX = "project/"
local seen = {}

local function exists(name)
	if seen[name] == nil then
		local path = pathForFile(PREFIX .. name, Docs)
		local f = path and io.open(path, "rb")
		seen[name] = f and true or false
		if f then f:close() end
	end
	return seen[name]
end

local function isUD(v) return type(v) == "userdata" end

-- Заменяет «файл из ресурсов» на файл из копии проекта, если он там есть
local function rewrite(a, i)
	local name = a[i]
	if type(name) ~= "string" or not exists(name) then return end
	local nextValue = a[i + 1]
	if isUD(nextValue) then
		if nextValue ~= Res then return end
		a[i + 1] = Docs
	else
		for k = a.n, i + 1, -1 do a[k + 1] = a[k] end
		a.n = a.n + 1
		a[i + 1] = Docs
	end
	a[i] = PREFIX .. name
end

local function wrap(tbl, field, index)
	local orig = tbl and tbl[field]
	if type(orig) ~= "function" then return end
	tbl[field] = function(...)
		local a = { n = select("#", ...), ... }
		local i = index
		if i == "auto" then
			if type(a[1]) == "string" then i = 1 elseif type(a[2]) == "string" then i = 2 else i = nil end
		end
		if i then rewrite(a, i) end
		return orig(unpack(a, 1, a.n))
	end
end

local function redirectResources()
	wrap(display, "newImage", "auto")
	wrap(display, "newImageRect", "auto")
	wrap(graphics, "newImageSheet", 1)
	wrap(graphics, "newMask", 1)
	wrap(graphics, "newOutline", 2)
	wrap(audio, "loadSound", 1)
	wrap(audio, "loadStream", 1)
	wrap(media, "newEventSound", 1)
	local newTexture = graphics.newTexture
	if newTexture then
		graphics.newTexture = function(params, ...)
			if type(params) == "table" and type(params.filename) == "string"
				and (params.baseDir == nil or params.baseDir == Res) and exists(params.filename) then
				local copy = {}
				for k, v in pairs(params) do copy[k] = v end
				copy.filename = PREFIX .. params.filename
				copy.baseDir = Docs
				return newTexture(copy, ...)
			end
			return newTexture(params, ...)
		end
	end
	system.pathForFile = function(name, base)
		if type(name) == "string" and (base == nil or base == Res) and exists(name) then
			return pathForFile(PREFIX .. name, Docs)
		end
		return pathForFile(name, base)
	end
end

local function readFile(path)
	local f = io.open(path, "rb")
	if not f then return nil end
	local data = f:read("*a")
	f:close()
	return data
end

local function runProject(root)
	package.path = root .. "/?.lua;" .. root .. "/?/init.lua;" .. package.path
	table.insert(package.loaders, 2, function(name)
		local rel = name:gsub("%.", "/")
		for _, p in ipairs({ rel .. ".lua", rel .. "/init.lua" }) do
			local src = readFile(root .. "/" .. p)
			if src then
				local fn, err = loadstring(src, "@" .. p)
				if not fn then error(err, 0) end
				return fn
			end
		end
		return "\n\tno project file '" .. rel .. ".lua'"
	end)
	redirectResources()
	local src = readFile(root .. "/main.lua")
	local fn, err = loadstring(src or "", "@main.lua")
	if not fn then
		addLog(err, "error")
		sim.open()
		return
	end
	local ok, problem = xpcall(fn, function(m) return debug.traceback(tostring(m), 2) end)
	if not ok then
		addLog(problem, "error")
		sim.open()
	end
end

-- ===== старт, доступ к файлам, перезапуск при возвращении =====
local waitingAccess, started, suspended = false, false, false
local projectRoot, startStamp
local checkRestart
local function stampPath() return sim.extDir() .. "/Solar-Mide/ide.stamp" end

local function begin()
	if not sim.hasAccess() then
		waitingAccess = true
		sim.alert(T("Нет доступа", "No access"),
			T("Для запуска проекта нужен доступ ко всем файлам", "All files access is needed to run the project"),
			T("Выдать доступ", "Grant access"), function() sim.requestAccess() end)
		return
	end
	os.remove(sim.extDir() .. "/Solar-Mide/autorun.flag")
	local cfg = readFile(sim.extDir() .. "/Solar-Mide/simulator.cfg")
	local root = cfg and cfg:match("^[^\r\n]+")
	if not root or not readFile(root .. "/main.lua") then
		sim.alert(T("Проект не выбран", "No project"),
			T("Откройте проект в Solar-Mide и нажмите «Запуск».", "Open a project in Solar-Mide and press Run."), "OK")
		return
	end
	projectRoot, startStamp = root, readFile(stampPath())
	addLog(T("Загрузка проекта...", "Loading the project..."), "info")
	sim.sync(root, pathForFile("project", Docs), function(event)
		if event.phase == "done" then
			addLog(T("Проект загружен: изменено ", "Project loaded: changed ") .. event.copied .. T(", удалено ", ", removed ") .. event.deleted, "info")
			started = true
			runProject(pathForFile("project", Docs))
		else
			addLog(T("Не удалось загрузить проект: ", "Could not load the project: ") .. tostring(event.message), "error")
			sim.open()
		end
	end)
end

-- перезапуск только если заходили в Solar-Mide или изменились файлы проекта
local checking = false

function checkRestart()
	if not started or checking then return end
	if readFile(stampPath()) ~= startStamp then
		sim.restart()
		return
	end
	checking = true
	sim.sync(projectRoot, pathForFile("project", Docs), function(event)
		checking = false
		if event.phase == "done" and ((tonumber(event.copied) or 0) > 0 or (tonumber(event.deleted) or 0) > 0) then
			sim.restart()
		end
	end)
end

Runtime:addEventListener("system", function(event)
	if event.type == "applicationSuspend" then
		suspended = true
	elseif event.type == "applicationResume" then
		if waitingAccess then
			if sim.hasAccess() then
				waitingAccess, suspended = false, false
				begin()
			end
		elseif suspended then
			suspended = false
			checkRestart()
		end
	end
end)

begin()
