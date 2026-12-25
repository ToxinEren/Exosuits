import sys; sys.dont_write_bytecode = True
sys.path.insert(0, '@BLOCCO@/m4e/disegno/py')
sys.path.insert(0, '@BLOCCO@/m4e/proposta/py')
from posed import *
import curve
W = {'oggi': 'std', 'pesante': 'hvy'}
IMG = '@BLOCCO@/m4e/proposta/img/'
PIL = ('head', 'body', 'rarm', 'larm')
def moves(p, plates=False):
    h = p['hinge']; a, o = p['arm'], p['out']
    m = []
    R, L = ('pieceRightArm', 'pieceLeftArm') if plates else ('armorRightArm', 'armorLeftArm')
    m.append((R, rz(a), (5, 22, 0), (o, 0, 0))); m.append((L, rz(-a), (-5, 22, 0), (-o, 0, 0)))
    m.append(('pieceHelmet_', rx(p['tilt']), (0,) + tuple(h), (0, p['up'], 0)))
    return m
def cell(which, p, cam, plates=False, pilot=(), hide=(), lit=True):
    w = W[which]
    return shot(w, pose_model(w, moves(p, plates), pilot=pilot, hide=hide), cam, lit=lit)
P0 = dict(up=0, tilt=0, hinge=(26, 6), arm=0, out=0)
