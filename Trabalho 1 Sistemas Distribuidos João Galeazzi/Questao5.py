import threading, time, random, queue

processos = []
coordenador = None
lock_coord = threading.Lock()
used_ids = set()

class Processo(threading.Thread):
    def __init__(self, id):
        super().__init__()
        self.id = id
        self.is_coord = False
        self.q = queue.Queue()
        self.vivo = True

    def run(self):
        global coordenador, processos
        while self.vivo:
            time.sleep(random.randint(10,25))
            if self.is_coord or not self.vivo:
                continue
            try:
                with lock_coord:
                    if not coordenador or not coordenador.is_coord:
                        raise Exception("Sem coordenador ativo")
                    print(f"[{time.strftime('%X')}] Processo {self.id} pediu acesso")
                    coordenador.q.put(self.id)

                while True:
                    with lock_coord:
                        if coordenador and coordenador.is_coord:
                            if not coordenador.q.empty() and coordenador.q.queue[0] == self.id:
                                break
                        else:
                            raise Exception("Coordenador caiu")
                    time.sleep(1)

                self.in_cs = True
                print(f"[{time.strftime('%X')}] Processo {self.id} entrou na seção crítica")
                time.sleep(random.randint(5,15))
                self.in_cs = False
                with lock_coord:
                    if coordenador and coordenador.is_coord and not coordenador.q.empty() and coordenador.q.queue[0] == self.id:
                        coordenador.q.get()
                print(f"[{time.strftime('%X')}] Processo {self.id} saiu da seção crítica")

            except Exception as e:
                print(f"[{time.strftime('%X')}] Processo {self.id} falhou: {e}")

def coordenador_lifecycle():
    global coordenador, processos
    while True:
        time.sleep(60)
        with lock_coord:
            if coordenador:
                print(f"[{time.strftime('%X')}] Coordenador {coordenador.id} morreu")
                coordenador.is_coord = False
                coordenador.vivo = False
                coordenador.q.queue.clear()
                processos = [p for p in processos if p.vivo and not p.in_cs]
                if processos:
                    coordenador = random.choice(processos)
                    coordenador.is_coord = True
                    print(f"[{time.strftime('%X')}] Novo coordenador eleito: {coordenador.id}")
                else:
                    coordenador = None
                    print(f"[{time.strftime('%X')}] Nenhum processo ativo restante!")

def novos_processos():
    global processos, used_ids
    next_id = max(used_ids) + 1 if used_ids else 0
    while True:
        time.sleep(40)
        while next_id in used_ids:
            next_id += 1
        p = Processo(next_id)
        used_ids.add(next_id)
        processos.append(p)
        p.start()
        print(f"[{time.strftime('%X')}] Novo processo criado: {next_id}")
        next_id += 1

def main():
    global processos, coordenador, used_ids
    processos = [Processo(i) for i in range(3)]
    used_ids = set(p.id for p in processos)
    for p in processos:
        p.start()

    coordenador = random.choice(processos)
    coordenador.is_coord = True
    print(f"[{time.strftime('%X')}] Coordenador inicial: {coordenador.id}")

    threading.Thread(target=coordenador_lifecycle, daemon=True).start()
    threading.Thread(target=novos_processos, daemon=True).start()

    while True:
        time.sleep(1)

if __name__ == "__main__":
    main()
