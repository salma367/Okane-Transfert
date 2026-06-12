import { ComponentFixture, TestBed } from '@angular/core/testing';

import { TransferCreatePage } from './transfer-create';

describe('TransferCreatePage', () => {
  let component: TransferCreatePage;
  let fixture: ComponentFixture<TransferCreatePage>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [TransferCreatePage],
    }).compileComponents();

    fixture = TestBed.createComponent(TransferCreatePage);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
